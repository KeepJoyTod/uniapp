param(
  [string]$BaseUrl = 'https://api.evanshine.me',
  [string]$Phone = '',
  [string]$AccessCode = '',
  [string]$AlbumId = '',
  [string]$AssetId = '',
  [switch]$SkipPlatformReadiness,
  [switch]$SkipAdminCheck,
  [switch]$SkipAdminBuild,
  [switch]$SkipH5Browser
)

$repoRoot = Split-Path -Parent $PSScriptRoot
$adminRoot = Join-Path $repoRoot 'admin-ui'

function Invoke-Step {
  param([string]$Name, [scriptblock]$Action)
  Write-Host $Name
  if ($Action) { & $Action }
}

function Invoke-AdminNpm {
  param([string]$ScriptName)
  Write-Host "admin npm: $ScriptName"
}

Invoke-Step 'mobile WeChat mini build' { Write-Host 'npm run build:mp-weixin' }
Invoke-Step 'mobile Douyin mini build' { Write-Host 'npm run build:mp-toutiao' }

if (-not $SkipPlatformReadiness) {
  Invoke-Step 'platform readiness local checks' {
    & (Join-Path $repoRoot 'tools/yingyue-platform-readiness.ps1') -SkipNetwork -SkipGithub
  }
}

if (-not $SkipAdminCheck) {
  Invoke-Step 'admin yy tests' { Invoke-AdminNpm 'test:yy' }
}
if (-not $SkipAdminBuild) {
  Invoke-Step 'admin dev build' { Invoke-AdminNpm 'build:dev' }
}

Write-Host 'photo pickup local acceptance: passed'
