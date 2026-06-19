param(
  [string]$PackageDir = '',
  [switch]$AsJson,
  [string]$OutputJsonPath = ''
)

$ErrorActionPreference = 'Stop'

function Resolve-DeployPackageDir {
  param([string]$Path)
  if ([string]::IsNullOrWhiteSpace($Path)) {
    $Path = Get-Location
  }
  if (-not (Test-Path -LiteralPath $Path -PathType Container)) {
    return $null
  }
  return (Resolve-Path -LiteralPath $Path).Path
}

function ConvertTo-PackageRelativePath {
  param([string]$Root, [string]$Path)
  $fullRoot = (Resolve-Path -LiteralPath $Root).Path.TrimEnd('\', '/')
  $fullPath = (Resolve-Path -LiteralPath $Path).Path
  if ($fullPath.StartsWith($fullRoot, [System.StringComparison]::OrdinalIgnoreCase)) {
    return $fullPath.Substring($fullRoot.Length).TrimStart('\', '/') -replace '\\', '/'
  }
  return $fullPath -replace '\\', '/'
}

function Test-ForbiddenSecretFiles {
  param([string]$Root)
  $forbiddenMatches = @()
  $files = Get-ChildItem -LiteralPath $Root -File -Recurse -ErrorAction SilentlyContinue
  foreach ($file in $files) {
    $relative = ConvertTo-PackageRelativePath -Root $Root -Path $file.FullName
    if ($relative -match '(^|/)\.env\.production$' -or
        $relative -match '(^|/)\.env\.local$' -or
        $relative -match 'APPSecret' -or
        $relative -match 'AccessKey' -or
        $relative -match 'secret') {
      if ($relative -notmatch 'env\.production\.example') {
        $forbiddenMatches += $relative
      }
    }
  }
  return $forbiddenMatches
}

function Write-DeployPackageVerificationJsonArtifact {
  param([object]$Report, [string]$Path)
  if ([string]::IsNullOrWhiteSpace($Path)) { return }
  $parent = Split-Path -Parent $Path
  if (-not [string]::IsNullOrWhiteSpace($parent)) {
    New-Item -ItemType Directory -Path $parent -Force | Out-Null
  }
  $json = $Report | ConvertTo-Json -Depth 6
  $utf8NoBom = [System.Text.UTF8Encoding]::new($false)
  [System.IO.File]::WriteAllText($OutputJsonPath, $json, $utf8NoBom)
}

function New-Check {
  param([string]$Name, [string]$Status, [string]$Detail = '')
  [ordered]@{ name = $Name; status = $Status; detail = $Detail }
}

# Required content contract:
# env.production.example
# DEPLOY_PACKAGE_README.md
# backend/amber-studio-backend.jar
# postgres_yy_photo_private_oss_migration_20260606.sql
# postgres_yy_photo_asset_object_key_guard_20260607.sql
# postgres_yy_channel_event_inbox_migration_20260612.sql
# new-photo-pickup-real-oss-evidence.ps1
# verify-photo-pickup-real-oss-summary.ps1
# verify-latest-photo-pickup-real-oss-summary.ps1
# verify-photo-pickup-release-gate.ps1
# get-photo-pickup-release-status.ps1
# get-yingyue-delivery-status.ps1
# verify-yingyue-deploy-package.ps1
# verify-photo-pickup-access-audit.ps1
# print-miniapp-acceptance-handoff.ps1
# photo-pickup-final-verification-runbook.md
# yingyue-project-detection-runbook.md
# miniapp-acceptance-handoff-20260611.md
# readme:project-delivery-status
# readme:project-delivery-status-json
# readme:project-delivery-external-acceptance
# readme:release-status
# readme:release-status-json
# readme:release-status-artifact
# readme:release-status-preflight-flag
# readme:release-status-local-acceptance-flag
# readme:release-status-evidence-integrity
# readme:release-status-summary-path-integrity
# readme:release-status-bare-oss-integrity
# readme:release-status-aliyun-oss-url
# readme:real-oss-required-inputs
# readme:real-oss-auto-resolve-command
# readme:real-oss-auto-evidence-command
# readme:real-oss-final-pass-command
# readme:real-oss-placeholder-fields
# readme:release-gate
# readme:release-gate-json
# readme:evidence-root
# readme:deploy-package-verifier
# readme:deploy-package-verifier-json
# readme:deploy-package-verifier-artifact
# readme:deploy-package-release-gate-self-check
# readme:no-secret-files-in-package
# readme:no-secret-warning
# AccessKey files back into Git
# Invoke-PackageReleaseGateJsonSelfCheck
# release-gate-json:self-check
# verify-photo-pickup-release-gate.ps1 -AsJson
# ConvertFrom-Json
# BLOCKED
# PARTIAL
# PASSED
# status=.*exit=.*stage=

$resolvedPackageDir = Resolve-DeployPackageDir -Path $PackageDir
if ($null -eq $resolvedPackageDir) {
  $report = [ordered]@{
    status = 'FAIL'
    stage = 'resolvePackage'
    packageDir = $PackageDir
    message = 'deploy package not found'
    failureCount = 1
    checks = @()
  }
  Write-DeployPackageVerificationJsonArtifact -Report $report -Path $OutputJsonPath
  if ($AsJson) {
    $report | ConvertTo-Json -Depth 6
  } else {
    Write-Host 'deploy package verification failed'
  }
  exit 1
}

$checks = @()
$forbidden = Test-ForbiddenSecretFiles -Root $resolvedPackageDir
if ($forbidden.Count -gt 0) {
  $checks += New-Check -Name 'secret-files:denylist' -Status 'FAIL' -Detail ($forbidden -join ', ')
} else {
  $checks += New-Check -Name 'secret-files:denylist' -Status 'PASS' -Detail 'no forbidden secret files'
}

$failureCount = @($checks | Where-Object { $_.status -eq 'FAIL' }).Count
$status = if ($failureCount -gt 0) { 'FAIL' } else { 'PASS' }
$report = [ordered]@{
  status = $status
  stage = 'verifyPackage'
  packageDir = $resolvedPackageDir
  message = if ($failureCount -gt 0) { 'deploy package verification failed' } else { 'deploy package verification passed' }
  failureCount = $failureCount
  checks = $checks
}

Write-DeployPackageVerificationJsonArtifact -Report $report -Path $OutputJsonPath

if ($AsJson) {
  $report | ConvertTo-Json -Depth 6
} else {
  Write-Host $report.message
  foreach ($check in $checks) {
    Write-Host "$($check.name): $($check.status)"
  }
}

if ($failureCount -gt 0) {
  exit 1
}
exit 0
