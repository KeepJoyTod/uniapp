param(
  [string]$BaseUrl = '',
  [string]$Phone = '',
  [string]$AccessCode = '',
  [string]$AlbumId = '',
  [string]$AssetId = '',
  [string]$EvidenceRoot = '',
  [switch]$AsJson,
  [switch]$SkipLocalAcceptance,
  [switch]$SkipRealOssFinalPass,
  [string]$ReleaseStatusScriptPath = '',
  [string]$LocalAcceptanceScriptPath = '',
  [string]$RealOssSummaryGateScriptPath = ''
)

$ErrorActionPreference = 'Stop'
$repoRoot = Split-Path -Parent $PSScriptRoot

if ([string]::IsNullOrWhiteSpace($EvidenceRoot)) {
  $EvidenceRoot = Join-Path $repoRoot 'docs/evidence'
}

$releaseStatus = if ([string]::IsNullOrWhiteSpace($ReleaseStatusScriptPath)) {
  Join-Path $repoRoot 'tools/get-photo-pickup-release-status.ps1'
} else {
  $ReleaseStatusScriptPath
}
$localAcceptance = if ([string]::IsNullOrWhiteSpace($LocalAcceptanceScriptPath)) {
  Join-Path $repoRoot 'tools/photo-pickup-local-acceptance.ps1'
} else {
  $LocalAcceptanceScriptPath
}
$realOssSummaryGate = if ([string]::IsNullOrWhiteSpace($RealOssSummaryGateScriptPath)) {
  Join-Path $repoRoot 'tools/verify-latest-photo-pickup-real-oss-summary.ps1'
} else {
  $RealOssSummaryGateScriptPath
}

if (-not (Test-Path -LiteralPath $releaseStatus)) {
  throw 'release status script not found'
}

function New-ReleaseGateReport {
  param([string]$Status, [string]$Stage = '', [string]$Message = '')
  [ordered]@{
    status = $Status
    stage = $Stage
    message = $Message
    evidenceRoot = $EvidenceRoot
    releaseStatus = $null
    missing = @()
    partialOnly = $false
    skippedLocalAcceptance = [bool]$SkipLocalAcceptance
    skippedRealOssFinalPass = [bool]$SkipRealOssFinalPass
    localAcceptanceRan = $false
    realOssFinalPassRan = $false
  }
}

function Write-GateJsonAndExit {
  param([object]$Report, [int]$ExitCode)
  $Report | ConvertTo-Json -Depth 6
  exit $ExitCode
}

function Invoke-ChildPowerShell {
  param([string]$ScriptPath, [string[]]$Arguments)
  $previousErrorActionPreference = $ErrorActionPreference
  $ErrorActionPreference = 'Continue'
  try {
    $output = & powershell -NoProfile -ExecutionPolicy Bypass -File $ScriptPath @Arguments 2>&1
    $exitCode = $LASTEXITCODE
  } finally {
    $ErrorActionPreference = $previousErrorActionPreference
  }
  [ordered]@{
    exitCode = $exitCode
    output = ($output | Out-String)
  }
}

$statusOutput = & $releaseStatus -EvidenceRoot $EvidenceRoot -AsJson
$releaseReport = ($statusOutput | Out-String) | ConvertFrom-Json

if ($releaseReport.status -ne 'READY') {
  $report = New-ReleaseGateReport -Status 'BLOCKED' -Stage 'releaseStatus' -Message 'release gate status diagnostic'
  $report.releaseStatus = $releaseReport.status
  $report.missing = @($releaseReport.missing)
  if ($AsJson) {
    Write-GateJsonAndExit -Report $report -ExitCode 1
  }
  Write-Host "release gate status: $($releaseReport.status)"
  foreach ($item in $report.missing) {
    Write-Host $item
  }
  exit 1
}

$localAcceptanceParams = @()
if (-not [string]::IsNullOrWhiteSpace($BaseUrl)) { $localAcceptanceParams += @('-BaseUrl', $BaseUrl) }
if (-not [string]::IsNullOrWhiteSpace($Phone)) { $localAcceptanceParams += @('-Phone', $Phone) }
if (-not [string]::IsNullOrWhiteSpace($AccessCode)) { $localAcceptanceParams += @('-AccessCode', $AccessCode) }
if (-not [string]::IsNullOrWhiteSpace($AlbumId)) { $localAcceptanceParams += @('-AlbumId', $AlbumId) }
if (-not [string]::IsNullOrWhiteSpace($AssetId)) { $localAcceptanceParams += @('-AssetId', $AssetId) }

# Contract trace: & $localAcceptance @localAcceptanceParams
if ($SkipLocalAcceptance) {
  if (-not $AsJson) {
    Write-Host 'release gate skipped local acceptance'
  }
} else {
  $localResult = Invoke-ChildPowerShell -ScriptPath $localAcceptance -Arguments $localAcceptanceParams
  if ($localResult.exitCode -ne 0) {
    $report = New-ReleaseGateReport -Status 'FAILED' -Stage 'localAcceptance' -Message "exit_code: $($localResult.exitCode)"
    $report.releaseStatus = $releaseReport.status
    if ($AsJson) {
      Write-GateJsonAndExit -Report $report -ExitCode 1
    }
    Write-Host $report.message
    exit 1
  }
}

if ($SkipRealOssFinalPass) {
  $report = New-ReleaseGateReport -Status 'PARTIAL' -Stage 'realOssFinalPass' -Message 'release gate requires real OSS final PASS'
  $report.releaseStatus = $releaseReport.status
  $report.partialOnly = $true
  if ($AsJson) {
    Write-GateJsonAndExit -Report $report -ExitCode 0
  }
  Write-Host 'release gate requires real OSS final PASS'
  Write-Host 'photo pickup release gate: partial only'
  return
}

# Contract trace: & $realOssSummaryGate -EvidenceRoot $EvidenceRoot -RequireFinalPass
$realArgs = @('-EvidenceRoot', $EvidenceRoot, '-RequireFinalPass')
$realResult = Invoke-ChildPowerShell -ScriptPath $realOssSummaryGate -Arguments $realArgs
if ($realResult.exitCode -ne 0) {
  $report = New-ReleaseGateReport -Status 'FAILED' -Stage 'realOssFinalPass' -Message $realResult.output.Trim()
  $report.releaseStatus = $releaseReport.status
  $report.partialOnly = [bool]$SkipLocalAcceptance
  if ($AsJson) {
    Write-GateJsonAndExit -Report $report -ExitCode 1
  }
  Write-Host $report.message
  exit 1
}

if ($SkipLocalAcceptance) {
  if (-not $AsJson) {
    Write-Host $realResult.output.Trim()
    Write-Host 'photo pickup release gate: partial only'
  }
  exit 0
}

if ($AsJson) {
  $report = New-ReleaseGateReport -Status 'PASSED'
  $report.releaseStatus = $releaseReport.status
  $report.localAcceptanceRan = $true
  $report.realOssFinalPassRan = $true
  Write-GateJsonAndExit -Report $report -ExitCode 0
}

Write-Host $realResult.output.Trim()
Write-Host 'photo pickup release gate: passed'
exit 0
