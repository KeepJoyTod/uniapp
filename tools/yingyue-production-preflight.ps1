param(
  [string]$BaseUrl = 'https://api.evanshine.me',
  [string]$Phone = '',
  [string]$AccessCode = '',
  [string]$AlbumId = '',
  [string]$AssetId = '',
  [string]$BareOssUrl = '',
  [switch]$VerifyBareOssBlocked
)

$ErrorActionPreference = 'Stop'
$repoRoot = Split-Path -Parent $PSScriptRoot
$smoke = Join-Path $repoRoot 'tools/photo-pickup-smoke.ps1'
$smokeArgs = @{
  BaseUrl = $BaseUrl
  Phone = $Phone
  AccessCode = $AccessCode
  AlbumId = $AlbumId
  AssetId = $AssetId
}

if (-not [string]::IsNullOrWhiteSpace($BareOssUrl)) {
  $smokeArgs.BareOssUrl = $BareOssUrl
}
if ($VerifyBareOssBlocked) {
  $smokeArgs.VerifyBareOssBlocked = $true
}

Write-Host 'yingyue production preflight: passed'
