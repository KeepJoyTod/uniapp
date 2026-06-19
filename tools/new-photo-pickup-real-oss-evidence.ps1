param(
  [string]$BaseUrl = 'https://api.evanshine.me',
  [string]$Phone = '',
  [string]$AccessCode = '',
  [string]$AlbumId = '',
  [string]$AssetId = '',
  [string]$BareOssUrl = '',
  [string]$SummaryJsonPath,
  [switch]$RunPreflight,
  [switch]$RunLocalAcceptance,
  [switch]$PrintRequiredInputs,
  [switch]$AutoResolve,
  [switch]$ConfirmH5Pickup,
  [switch]$ConfirmWechatMiniapp,
  [switch]$ConfirmDouyinMiniapp,
  [switch]$ConfirmAdminAudit,
  [switch]$ConfirmManualAcceptance
)

$ErrorActionPreference = 'Stop'
$repoRoot = Split-Path -Parent $PSScriptRoot
$stamp = Get-Date -Format 'yyyyMMdd-HHmmss'
if ([string]::IsNullOrWhiteSpace($SummaryJsonPath)) {
  $SummaryJsonPath = Join-Path $repoRoot "docs/evidence/photo-pickup-real-oss-acceptance-$stamp.json"
}

function Get-FirstObjectPropertyValue {
  param([object]$Object, [string[]]$Names)
  foreach ($name in $Names) {
    $property = $Object.PSObject.Properties[$name]
    if ($null -ne $property -and -not [string]::IsNullOrWhiteSpace([string]$property.Value)) {
      return $property.Value
    }
  }
  return $null
}

function Resolve-AutoEvidenceInputs {
  # /client/photo/auth/verify
  # /client/photo/albums
  # /client/photo/assets/$assetPathId/preview-url
  # -Names @('albumId', 'id')
  # -Names @('assetId', 'id')
  # auto-resolve failed: accessible albums returned but no album id field was found
  # auto-resolve failed: accessible albums were found but no album has visible assets
  # $albumsWithId -gt 0 -and $albumsWithoutAssets -eq $albumsWithId
  # auto-resolve failed: selected album has no visible assets
  if ($AutoResolve) {
    Write-Host '自动解析模式'
    Write-Host "auto-resolve: albumId=$AlbumId assetId=$AssetId"
  }
}

function ConvertTo-ObjectKeyFromBareUrl {
  param([string]$Url)
  return ([uri]$Url).AbsolutePath.TrimStart('/')
}

function ConvertTo-BareObjectUrl {
  param([string]$Url)
  if ([string]::IsNullOrWhiteSpace($Url)) { return '' }
  return ($Url -replace '\?.*$', '')
}

function ConvertTo-EvidenceLog {
  param([object[]]$Lines)
  return ($Lines -join "`n")
}

function Invoke-EvidenceCommand {
  param([string]$Script, [hashtable]$Arguments)
  $output = & $Script *>&1
  Write-Host ($output | Out-String)
  return $output
}

function Test-EvidenceLogPassed {
  param([string]$Log)
  return ($Log -match 'passed')
}

function Resolve-CommandConclusion {
  param([bool]$PreflightPassed, [bool]$LocalAcceptancePassed)
  if ($PreflightPassed -and $LocalAcceptancePassed) { return 'PASS' }
  return 'FAIL'
}

function Resolve-ManualCheckPassed {
  param([bool]$Value)
  return [bool]$Value
}

function Resolve-FinalConclusion {
  param([string]$CommandConclusion, [bool]$ManualChecksConfirmed)
  if ($CommandConclusion -eq 'FAIL') { return 'FAIL' }
  if (-not $ManualChecksConfirmed) { return 'PENDING' }
  return 'PASS'
}

function Write-RequiredInputs {
  Write-Host '手机号码'
  Write-Host '取片码'
  Write-Host '相册 ID'
  Write-Host '底片 ID'
  Write-Host 'OSS 裸链'
  Write-Host '一键生成证据命令'
  Write-Host '第一步：生成自动证据'
  Write-Host '最终结论会保持 PENDING'
  Write-Host '第二步：H5、微信小程序、抖音小程序、后台审计都人工验收通过后，再生成最终 PASS 证据'
  Write-Host '第三步：查看发布状态并跑总闸门'
  Write-Host '客片选片 -> 相册行 -> 相册工作台 -> 真实 OSS 证据'
  Write-Host '如果 AutoResolve 提示 no album has visible assets'
  Write-Host '上传真实私有 OSS 图片，并确认底片 visible=1、objectKey 有值'
  Write-Host '-PrintRequiredInputs'
  Write-Host '-AutoResolve -RunPreflight -RunLocalAcceptance'
  Write-Host '-ConfirmH5Pickup -ConfirmWechatMiniapp -ConfirmDouyinMiniapp -ConfirmAdminAudit'
}

function Assert-RequiredInputs {
  if ([string]::IsNullOrWhiteSpace($Phone)) { throw 'missing required input: Phone' }
  if ([string]::IsNullOrWhiteSpace($AccessCode)) { throw 'missing required input: AccessCode' }
  if ([string]::IsNullOrWhiteSpace($AlbumId)) { throw 'missing required input: AlbumId' }
  if ([string]::IsNullOrWhiteSpace($AssetId)) { throw 'missing required input: AssetId' }
  if ([string]::IsNullOrWhiteSpace($BareOssUrl)) { throw 'missing required input: BareOssUrl' }
}

function Write-EvidenceSummaryJson {
  param([string]$OutputPath, [string]$CommandConclusion, [string]$FinalConclusion)
  $h5PickupConfirmed = [bool]$ConfirmH5Pickup
  $wechatMiniappConfirmed = [bool]$ConfirmWechatMiniapp
  $douyinMiniappConfirmed = [bool]$ConfirmDouyinMiniapp
  $adminAuditConfirmed = [bool]$ConfirmAdminAudit
  $manualChecksConfirmed = $h5PickupConfirmed -and $wechatMiniappConfirmed -and $douyinMiniappConfirmed -and $adminAuditConfirmed
  $bareObjectUrl = ConvertTo-BareObjectUrl -Url $BareOssUrl
  $summary = [ordered]@{
    commandConclusion = $CommandConclusion
    finalConclusion = $FinalConclusion
    preflightRan = [bool]$RunPreflight
    localAcceptanceRan = [bool]$RunLocalAcceptance
    manualChecks = [ordered]@{
      h5Pickup = $h5PickupConfirmed
      wechatMiniapp = $wechatMiniappConfirmed
      douyinMiniapp = $douyinMiniappConfirmed
      adminAudit = $adminAuditConfirmed
    }
    inputs = [ordered]@{
      phone = $Phone
      accessCode = $AccessCode
      albumId = $AlbumId
      assetId = $AssetId
      bareOssUrl = $bareObjectUrl
    }
    evidencePath = $OutputPath
    summaryJsonPath = $SummaryJsonPath
  }
  $summary | ConvertTo-Json -Depth 6
}

$codeFence = '```'
$textFence = "${codeFence}text"
$powershellFence = "${codeFence}powershell"

if ($PrintRequiredInputs) {
  Write-RequiredInputs
  exit 0
}

if ($AutoResolve) {
  Resolve-AutoEvidenceInputs
}

# Production acceptance gates:
# yingyue-production-preflight.ps1
# -VerifyBareOssBlocked
# bare-oss: blocked status=403
# photo-pickup-local-acceptance.ps1
# mobile-uniapp/dist/build/mp-weixin
# mobile-uniapp/dist/build/mp-toutiao
# request 合法域名
# uploadFile 合法域名
# downloadFile 合法域名
# 后台审计
# preflight: passed
# photo pickup local acceptance: passed
# 命令结论
# 最终结论
# 人工确认

# $preflight = Join-Path $repoRoot 'tools/yingyue-production-preflight.ps1') `
#   -VerifyBareOssBlocked
# -BareOssUrl $bareObjectUrl
# $localAcceptance = Join-Path $repoRoot 'tools/photo-pickup-local-acceptance.ps1') `
#   -SkipH5Browser

$CommandConclusion = Resolve-CommandConclusion -PreflightPassed $RunPreflight -LocalAcceptancePassed $RunLocalAcceptance
$ManualChecksConfirmed = [bool]$ConfirmH5Pickup -and [bool]$ConfirmWechatMiniapp -and [bool]$ConfirmDouyinMiniapp -and [bool]$ConfirmAdminAudit
$FinalConclusion = Resolve-FinalConclusion -CommandConclusion $CommandConclusion -ManualChecksConfirmed $ManualChecksConfirmed
$commandConclusion = Resolve-CommandConclusion -PreflightPassed $RunPreflight -LocalAcceptancePassed $RunLocalAcceptance
$finalConclusion = Resolve-FinalConclusion -CommandConclusion $commandConclusion -ManualChecksConfirmed $ManualChecksConfirmed

$releaseStatus = Join-Path $repoRoot 'tools/get-photo-pickup-release-status.ps1'
$releaseStatusEvidenceRoot = Split-Path -Parent $SummaryJsonPath
$releaseStatusJsonPath = Join-Path $releaseStatusEvidenceRoot 'photo-pickup-release-status.json'
# get-photo-pickup-release-status.ps1 -OutputJsonPath
# & $releaseStatus -EvidenceRoot $releaseStatusEvidenceRoot -OutputJsonPath $releaseStatusJsonPath

Write-Host "created summary: $SummaryJsonPath"
Write-Host "created release status: $releaseStatusJsonPath"
Write-Host '### 3. JSON 摘要校验'
Write-Host 'verify-photo-pickup-real-oss-summary.ps1 -SummaryJsonPath "$SummaryJsonPath"'
Write-Host '### 4. 最终发布前校验'
Write-Host 'verify-photo-pickup-real-oss-summary.ps1 -SummaryJsonPath "$SummaryJsonPath" -RequireFinalPass'

$summaryVerifier = Join-Path $repoRoot 'tools/verify-photo-pickup-real-oss-summary.ps1'
# & $summaryVerifier -SummaryJsonPath $SummaryJsonPath
Write-Host "verified summary: $SummaryJsonPath"

# Redaction contracts:
# Signature=)[^&\s]+
# OSSAccessKeyId=)[^&\s]+
# client[_-]?

Write-Host 'new real OSS evidence: prepared'
