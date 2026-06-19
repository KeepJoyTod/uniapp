param(
  [string]$EvidenceRoot = '',
  [switch]$AsJson,
  [string]$OutputJsonPath = ''
)

$ErrorActionPreference = 'Stop'

if ([string]::IsNullOrWhiteSpace($EvidenceRoot)) {
  $EvidenceRoot = Join-Path (Get-Location) 'docs/evidence'
}

$nextUploadImage = '在后台客片选片上传真实私有 OSS 图片，并从相册工作台复制 albumId/assetId/objectKey/OSS 裸链'
$nextRequiredInputs = '.\tools\new-photo-pickup-real-oss-evidence.ps1 -PrintRequiredInputs'
$nextAutoResolveEvidence = '.\tools\new-photo-pickup-real-oss-evidence.ps1 -Phone "<手机号>" -AccessCode "<取片码>" -AutoResolve -RunPreflight -RunLocalAcceptance'
$nextAutoResolveFinalPassEvidence = '.\tools\new-photo-pickup-real-oss-evidence.ps1 -Phone "<手机号>" -AccessCode "<取片码>" -AutoResolve -RunPreflight -RunLocalAcceptance -ConfirmH5Pickup -ConfirmWechatMiniapp -ConfirmDouyinMiniapp -ConfirmAdminAudit'
$nextGenerateEvidence = '.\tools\new-photo-pickup-real-oss-evidence.ps1 -Phone "<手机号>" -AccessCode "<取片码>" -AlbumId "<相册ID>" -AssetId "<底片ID>" -BareOssUrl "https://<bucket>.oss-cn-beijing.aliyuncs.com/<object-key>" -RunPreflight -RunLocalAcceptance'
$nextGenerateFinalPassEvidence = '.\tools\new-photo-pickup-real-oss-evidence.ps1 -Phone "<手机号>" -AccessCode "<取片码>" -AlbumId "<相册ID>" -AssetId "<底片ID>" -BareOssUrl "https://<bucket>.oss-cn-beijing.aliyuncs.com/<object-key>" -RunPreflight -RunLocalAcceptance -ConfirmH5Pickup -ConfirmWechatMiniapp -ConfirmDouyinMiniapp -ConfirmAdminAudit'
$nextReleaseGate = '.\tools\verify-photo-pickup-release-gate.ps1'

function Get-PropertyValue {
  param([object]$Object, [string]$Name)
  if ($null -eq $Object) { return $null }
  $property = $Object.PSObject.Properties[$Name]
  if ($null -eq $property) { return $null }
  return $property.Value
}

function Test-StrictTrue {
  param([object]$Value)
  return (($Value -is [bool]) -and $Value)
}

function Test-AliyunOssBareObjectUrl {
  param([string]$Url)
  if ([string]::IsNullOrWhiteSpace($Url)) { return $false }
  return ($Url -match '^https://[^/?#]+\.oss-cn-[a-z0-9-]+\.aliyuncs\.com/[^?#]+$')
}

function New-BaseReport {
  [ordered]@{
    status = 'BLOCKED'
    evidenceRoot = $EvidenceRoot
    latestSummaryJsonPath = $null
    commandConclusion = $null
    finalConclusion = $null
    preflightRan = $false
    localAcceptanceRan = $false
    manualChecks = [ordered]@{
      h5Pickup = $false
      wechatMiniapp = $false
      douyinMiniapp = $false
      adminAudit = $false
    }
    missing = @()
    nextCommands = @(
      $nextUploadImage,
      $nextRequiredInputs,
      $nextAutoResolveEvidence,
      $nextAutoResolveFinalPassEvidence,
      $nextGenerateEvidence,
      $nextGenerateFinalPassEvidence,
      $nextReleaseGate
    )
  }
}

$report = New-BaseReport

if (-not (Test-Path -LiteralPath $EvidenceRoot)) {
  New-Item -ItemType Directory -Path $EvidenceRoot -Force | Out-Null
}

$latest = Get-ChildItem -LiteralPath $EvidenceRoot -Filter 'photo-pickup-real-oss-acceptance-*.json' -File -ErrorAction SilentlyContinue |
  Sort-Object LastWriteTime -Descending |
  Select-Object -First 1

if ($null -eq $latest) {
  $report.missing = @('real OSS evidence summary')
} else {
  $report.latestSummaryJsonPath = $latest.FullName
  try {
    $summary = Get-Content -LiteralPath $latest.FullName -Raw | ConvertFrom-Json
  } catch {
    $report.missing += 'readable real OSS evidence summary'
    $summary = $null
  }

  if ($null -ne $summary) {
    $report.commandConclusion = Get-PropertyValue $summary 'commandConclusion'
    $report.finalConclusion = Get-PropertyValue $summary 'finalConclusion'
    $report.preflightRan = Test-StrictTrue (Get-PropertyValue $summary 'preflightRan')
    $report.localAcceptanceRan = Test-StrictTrue (Get-PropertyValue $summary 'localAcceptanceRan')

    $manualChecks = Get-PropertyValue $summary 'manualChecks'
    foreach ($name in @('h5Pickup', 'wechatMiniapp', 'douyinMiniapp', 'adminAudit')) {
      $report.manualChecks[$name] = Test-StrictTrue (Get-PropertyValue $manualChecks $name)
    }

    if ($report.commandConclusion -ne 'PASS') { $report.missing += 'automatic command conclusion PASS' }
    if ($report.finalConclusion -ne 'PASS') { $report.missing += 'final conclusion PASS' }
    if (-not $report.preflightRan) { $report.missing += 'production preflight run' }
    if (-not $report.localAcceptanceRan) { $report.missing += 'local pickup acceptance run' }
    if (-not $report.manualChecks.h5Pickup) { $report.missing += 'H5 pickup acceptance' }
    if (-not $report.manualChecks.wechatMiniapp) { $report.missing += 'WeChat miniapp acceptance' }
    if (-not $report.manualChecks.douyinMiniapp) { $report.missing += 'Douyin miniapp acceptance' }
    if (-not $report.manualChecks.adminAudit) { $report.missing += 'admin audit acceptance' }

    $evidencePath = Get-PropertyValue $summary 'evidencePath'
    if ([string]::IsNullOrWhiteSpace($evidencePath) -or -not (Test-Path -LiteralPath $evidencePath)) {
      $report.missing += 'real OSS evidence markdown file'
    }

    $summaryJsonPath = Get-PropertyValue $summary 'summaryJsonPath'
    if ([string]::IsNullOrWhiteSpace($summaryJsonPath)) {
      $report.missing += 'summary path matches checked file'
    } else {
      try {
        $actualSummaryPath = (Resolve-Path -LiteralPath $latest.FullName).Path
        $declaredSummaryPath = (Resolve-Path -LiteralPath $summaryJsonPath -ErrorAction Stop).Path
        if ($actualSummaryPath -ne $declaredSummaryPath) {
          $report.missing += 'summary path matches checked file'
        }
      } catch {
        $report.missing += 'summary path matches checked file'
      }
    }

    $inputs = Get-PropertyValue $summary 'inputs'
    $phone = [string](Get-PropertyValue $inputs 'phone')
    $accessCode = [string](Get-PropertyValue $inputs 'accessCode')
    $albumId = [string](Get-PropertyValue $inputs 'albumId')
    $assetId = [string](Get-PropertyValue $inputs 'assetId')
    $bareOssUrl = [string](Get-PropertyValue $inputs 'bareOssUrl')

    if ([string]::IsNullOrWhiteSpace($phone)) { $report.missing += 'real OSS evidence phone' }
    if ([string]::IsNullOrWhiteSpace($accessCode)) { $report.missing += 'real OSS evidence access code' }
    if ([string]::IsNullOrWhiteSpace($albumId)) { $report.missing += 'real OSS evidence album id' }
    if ([string]::IsNullOrWhiteSpace($assetId)) { $report.missing += 'real OSS evidence asset id' }

    if ($bareOssUrl -match 'Signature=|OSSAccessKeyId=') {
      $report.missing += 'sanitized bare OSS URL'
    } elseif (-not (Test-AliyunOssBareObjectUrl $bareOssUrl)) {
      $report.missing += 'HTTPS Aliyun OSS bare object URL'
    }
  }
}

if ($report.missing.Count -eq 0) {
  $report.status = 'READY'
} else {
  $report.status = 'BLOCKED'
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
  Write-Host "status: $($report.status)"
  foreach ($item in $report.missing) {
    Write-Host "missing: $item"
  }
  foreach ($command in $report.nextCommands) {
    Write-Host "next: $command"
  }
}

exit 0
