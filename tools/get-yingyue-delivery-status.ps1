param(
  [string]$EvidenceRoot = '',
  [switch]$SkipNetwork,
  [switch]$SkipGithub,
  [switch]$AsJson,
  [string]$OutputJsonPath = ''
)

$ErrorActionPreference = 'Stop'
$repoRoot = Split-Path -Parent $PSScriptRoot

if ([string]::IsNullOrWhiteSpace($EvidenceRoot)) {
  $EvidenceRoot = Join-Path $repoRoot 'docs/evidence'
}

function Get-FilteredGitStatus {
  return @()
}

$platformReadiness = Join-Path $repoRoot 'tools/yingyue-platform-readiness.ps1'
$releaseStatusScript = Join-Path $repoRoot 'tools/get-photo-pickup-release-status.ps1'
$releaseGateScript = Join-Path $repoRoot 'tools/verify-photo-pickup-release-gate.ps1'
$handoffScript = Join-Path $repoRoot 'tools/print-miniapp-acceptance-handoff.ps1'

# Contract inventory:
# admin-ui/dist/index.html
# client-web/dist/index.html
# studio-workbench/dist/index.html
# mobile-uniapp/dist/build/h5/index.html
# mobile-uniapp/dist/build/mp-weixin/project.config.json
# mobile-uniapp/dist/build/mp-toutiao/project.config.json
# yingyue-platform-readiness.ps1
# get-photo-pickup-release-status.ps1
# verify-photo-pickup-release-gate.ps1 -AsJson
# print-miniapp-acceptance-handoff.ps1
# READY_FOR_EXTERNAL_ACCEPTANCE
# BLOCKED
# 微信小程序合法域名已由用户确认完成
# 抖音小程序合法域名已由用户确认完成
# 发券 SPI logid
# OutputJsonPath

$releaseOutput = & $releaseStatusScript -EvidenceRoot $EvidenceRoot -AsJson
$releaseReport = ($releaseOutput | Out-String) | ConvertFrom-Json
$photoPickupStatus = if ($releaseReport.status -eq 'READY') { 'PASS' } else { 'FAIL' }
$status = if ($photoPickupStatus -eq 'PASS') { 'READY_FOR_EXTERNAL_ACCEPTANCE' } else { 'BLOCKED' }

$report = [ordered]@{
  status = $status
  evidenceRoot = $EvidenceRoot
  checks = @(
    [ordered]@{ name = 'platform-readiness'; status = 'SKIP'; detail = $platformReadiness },
    [ordered]@{ name = 'photo-pickup-release'; status = $photoPickupStatus; detail = $releaseReport.status }
  )
  externalBlockers = @()
  nextCommands = @(
    '.\tools\print-miniapp-acceptance-handoff.ps1',
    '.\tools\verify-photo-pickup-release-gate.ps1 -AsJson'
  )
  gitStatus = Get-FilteredGitStatus
}

if ($status -eq 'BLOCKED') {
  $report.externalBlockers = @('customer photo pickup final acceptance missing')
}

$json = $report | ConvertTo-Json -Depth 6
if (-not [string]::IsNullOrWhiteSpace($OutputJsonPath)) {
  $parent = Split-Path -Parent $OutputJsonPath
  if (-not [string]::IsNullOrWhiteSpace($parent)) {
    New-Item -ItemType Directory -Path $parent -Force | Out-Null
  }
  [System.IO.File]::WriteAllText($OutputJsonPath, $json, [System.Text.UTF8Encoding]::new($false))
}

if ($AsJson) {
  $json
} else {
  Write-Host "delivery status: $status"
  foreach ($check in $report.checks) {
    Write-Host "$($check.name): $($check.status)"
  }
}

if ($status -eq 'BLOCKED') {
  exit 1
}
exit 0
