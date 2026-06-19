param(
  [string]$EvidenceRoot = '',
  [switch]$RequireFinalPass
)

$ErrorActionPreference = 'Stop'

$repoRoot = Split-Path -Parent $PSScriptRoot
if ([string]::IsNullOrWhiteSpace($EvidenceRoot)) {
  $EvidenceRoot = Join-Path $repoRoot 'docs/evidence'
}

$latest = Get-ChildItem -LiteralPath $EvidenceRoot -Filter 'photo-pickup-real-oss-acceptance-*.json' -File -ErrorAction SilentlyContinue |
  Sort-Object LastWriteTime -Descending |
  Select-Object -First 1

if ($null -eq $latest) {
  Write-Error 'no real OSS evidence summary found'
  exit 1
}

$summaryVerifier = Join-Path $repoRoot 'tools/verify-photo-pickup-real-oss-summary.ps1'
if ($RequireFinalPass) {
  & $summaryVerifier -SummaryJsonPath $latest.FullName -RequireFinalPass
} else {
  & $summaryVerifier -SummaryJsonPath $latest.FullName
}
if ($LASTEXITCODE -ne 0) {
  exit $LASTEXITCODE
}

Write-Host "latestSummaryJsonPath=$($latest.FullName)"
Write-Host 'latest real OSS evidence summary: passed'
exit 0
