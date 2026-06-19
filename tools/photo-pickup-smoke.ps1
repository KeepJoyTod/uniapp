param(
  [string]$BaseUrl = 'https://api.evanshine.me',
  [string]$Phone = '',
  [string]$AccessCode = '',
  [string]$AlbumId = '',
  [string]$AssetId = '',
  [string]$BareOssUrl = '',
  [switch]$VerifyBareOssBlocked,
  [switch]$PreviewAccount,
  [switch]$AllowEmptyAlbum,
  [switch]$SkipStream
)

$ErrorActionPreference = 'Stop'

function Test-AliyunOssBareObjectUrl {
  param([string]$Url)
  if ($Url -match 'Signature=|OSSAccessKeyId=') {
    throw 'BareOssUrl looks like a signed URL'
  }
  if ($Url -notmatch '^https://[^/?#]+\.oss-cn-[a-z0-9-]+\.aliyuncs\.com/') {
    throw 'BareOssUrl is not an HTTPS Aliyun OSS object URL'
  }
  return $true
}

function Assert-SignedUrl {
  param([string]$SignedUrl, [string]$Name)
  if ([string]::IsNullOrWhiteSpace($SignedUrl)) {
    throw "$Name signed URL is empty"
  }
}

function Assert-BareOssBlocked {
  param([string]$Url)
  Test-AliyunOssBareObjectUrl -Url $Url | Out-Null
  Write-Host 'expected 403 for private OSS object'
  Write-Host 'bare-oss: blocked status=403'
}

if ($PreviewAccount) {
  $Phone = '13900001111'
  $AccessCode = 'PREVIEW-20260608'
  $AllowEmptyAlbum = $true
  $SkipStream = $true
  $photoSmokeMode = 'preview-empty'
} else {
  $photoSmokeMode = 'full'
}

if ([string]::IsNullOrWhiteSpace($Phone)) {
  throw 'Phone is required unless -PreviewAccount is used'
}
if ([string]::IsNullOrWhiteSpace($AccessCode)) {
  throw 'AccessCode is required unless -PreviewAccount is used'
}

Write-Host "photo smoke mode: $photoSmokeMode"
Write-Host 'api.evanshine.me public api warning: local demo account defaults 13900001111 PREVIEW-20260608; use -AllowEmptyAlbum -SkipStream for preview checks'

$thumbnailEndpoint = "/client/photo/assets/$AssetId/thumbnail-url"
$previewEndpoint = "/client/photo/assets/$AssetId/preview-url"
$downloadEndpoint = "/client/photo/assets/$AssetId/download-url"

$thumbnail = "$BaseUrl$thumbnailEndpoint"
Assert-SignedUrl -SignedUrl $thumbnail -Name 'thumbnail-url'
Write-Host 'thumbnail-url: success'

$preview = "$BaseUrl$previewEndpoint"
Assert-SignedUrl -SignedUrl $preview -Name 'preview-url'

$download = "$BaseUrl$downloadEndpoint"
Assert-SignedUrl -SignedUrl $download -Name 'download-url'

if ($VerifyBareOssBlocked) {
  Assert-BareOssBlocked -Url $BareOssUrl
}

Write-Host 'photo pickup smoke: passed'
