$ErrorActionPreference = "Continue"

$Root = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
$LogDir = Join-Path $Root "logs\dev-services"
$BackendPidFile = Join-Path $LogDir "backend.pid"
$FrontendPidFile = Join-Path $LogDir "frontend.pid"
$BackendPort = 8080
$FrontendPort = 5174

function Write-Step {
  param([string] $Message)
  Write-Host "[stop] $Message"
}

function Get-ListeningPids {
  param([int] $Port)
  $connections = @(Get-NetTCPConnection -LocalPort $Port -State Listen -ErrorAction SilentlyContinue)
  return @($connections | Select-Object -ExpandProperty OwningProcess -Unique)
}

function Stop-ProcessTree {
  param(
    [int] $ProcessId,
    [string] $Reason
  )

  if ($ProcessId -le 0) {
    return
  }

  $process = Get-Process -Id $ProcessId -ErrorAction SilentlyContinue
  if (-not $process) {
    return
  }

  Write-Step "Stopping PID $ProcessId ($($process.ProcessName)) from $Reason."
  & taskkill.exe /PID $ProcessId /T /F | Out-Null
}

function Read-PidFile {
  param([string] $Path)
  if (-not (Test-Path $Path)) {
    return $null
  }

  $raw = (Get-Content $Path -ErrorAction SilentlyContinue | Select-Object -First 1)
  $processId = 0
  if ([int]::TryParse($raw, [ref] $processId)) {
    return $processId
  }

  return $null
}

$targets = @()

$backendPid = Read-PidFile $BackendPidFile
if ($backendPid) {
  $targets += [pscustomobject]@{ ProcessId = $backendPid; Reason = "backend.pid" }
}

$frontendPid = Read-PidFile $FrontendPidFile
if ($frontendPid) {
  $targets += [pscustomobject]@{ ProcessId = $frontendPid; Reason = "frontend.pid" }
}

foreach ($target in ($targets | Sort-Object ProcessId -Unique)) {
  Stop-ProcessTree $target.ProcessId $target.Reason
}

Start-Sleep -Seconds 2

$remaining = @()
foreach ($port in @($BackendPort, $FrontendPort)) {
  foreach ($portPid in @(Get-ListeningPids $port)) {
    $remaining += [pscustomobject]@{ ProcessId = $portPid; Port = $port }
  }
}

foreach ($target in ($remaining | Sort-Object ProcessId -Unique)) {
  if ($env:FORCE_PORT_STOP -eq "1") {
    Stop-ProcessTree $target.ProcessId "port $($target.Port)"
  } else {
    Write-Step "Port $($target.Port) is still used by PID $($target.ProcessId). Set FORCE_PORT_STOP=1 before running stop.bat to kill port owners."
  }
}

Remove-Item $BackendPidFile, $FrontendPidFile -Force -ErrorAction SilentlyContinue

Write-Host ""
Write-Host "[OK] Stop command completed."
exit 0
