$ErrorActionPreference = "Stop"

$Root = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
$BackendDir = Join-Path $Root "backend"
$LogDir = Join-Path $Root "logs\dev-services"
$BackendPidFile = Join-Path $LogDir "backend.pid"
$FrontendPidFile = Join-Path $LogDir "frontend.pid"
$BackendRunner = Join-Path $LogDir "run-backend.cmd"
$FrontendRunner = Join-Path $LogDir "run-frontend.cmd"
$BackendOut = Join-Path $LogDir "backend.out.log"
$BackendErr = Join-Path $LogDir "backend.err.log"
$FrontendOut = Join-Path $LogDir "frontend.out.log"
$FrontendErr = Join-Path $LogDir "frontend.err.log"

$BackendPort = 8080
$FrontendPort = 5174
$UseMysql = $env:USE_MYSQL -eq "1"

function Write-Step {
  param([string] $Message)
  Write-Host "[start] $Message"
}

function Get-ListeningPids {
  param([int] $Port)
  $connections = @(Get-NetTCPConnection -LocalPort $Port -State Listen -ErrorAction SilentlyContinue)
  return @($connections | Select-Object -ExpandProperty OwningProcess -Unique)
}

function Require-Command {
  param([string] $Name)
  $command = Get-Command $Name -ErrorAction SilentlyContinue
  if (-not $command) {
    throw "$Name was not found in PATH."
  }
  return $command.Source
}

function Clear-StalePid {
  param([string] $Path)
  if (-not (Test-Path $Path)) {
    return
  }

  $raw = (Get-Content $Path -ErrorAction SilentlyContinue | Select-Object -First 1)
  $processId = 0
  if ([int]::TryParse($raw, [ref] $processId) -and (Get-Process -Id $processId -ErrorAction SilentlyContinue)) {
    throw "A previous service process is still running with PID $processId. Run stop.bat first."
  }

  Remove-Item $Path -Force -ErrorAction SilentlyContinue
}

function Assert-PortFree {
  param(
    [string] $Name,
    [int] $Port
  )

  $pids = @(Get-ListeningPids $Port)
  if ($pids.Count -gt 0) {
    throw "$Name port $Port is already in use by PID(s): $($pids -join ', '). Run stop.bat or free the port first."
  }
}

function Write-LogTail {
  param(
    [string] $Name,
    [string] $Path
  )

  if (-not (Test-Path $Path)) {
    return
  }

  Write-Host "----- $Name tail: $Path -----"
  Get-Content $Path -Tail 40 | ForEach-Object { Write-Host $_ }
}

function Wait-ForPort {
  param(
    [string] $Name,
    [int] $Port,
    [int] $TimeoutSeconds,
    [System.Diagnostics.Process] $Process,
    [string] $StdoutPath,
    [string] $StderrPath
  )

  $deadline = (Get-Date).AddSeconds($TimeoutSeconds)
  while ((Get-Date) -lt $deadline) {
    $pids = @(Get-ListeningPids $Port)
    if ($pids.Count -gt 0) {
      Write-Step "$Name is listening on port $Port."
      return $true
    }

    if ($Process -and $Process.HasExited) {
      Write-LogTail "$Name stdout" $StdoutPath
      Write-LogTail "$Name stderr" $StderrPath
      return $false
    }

    Start-Sleep -Seconds 1
  }

  Write-LogTail "$Name stdout" $StdoutPath
  Write-LogTail "$Name stderr" $StderrPath
  return $false
}

function Stop-ProcessTree {
  param([int] $ProcessId)
  if ($ProcessId -le 0) {
    return
  }

  $process = Get-Process -Id $ProcessId -ErrorAction SilentlyContinue
  if ($process) {
    & taskkill.exe /PID $ProcessId /T /F | Out-Null
  }
}

function Start-Runner {
  param(
    [string] $Name,
    [string] $Runner,
    [string] $WorkingDirectory,
    [string] $StdoutPath,
    [string] $StderrPath,
    [string] $PidPath
  )

  Remove-Item $StdoutPath, $StderrPath -Force -ErrorAction SilentlyContinue
  $startInfo = New-Object System.Diagnostics.ProcessStartInfo
  $startInfo.FileName = $Runner
  $startInfo.WorkingDirectory = $WorkingDirectory
  $startInfo.UseShellExecute = $true
  $startInfo.WindowStyle = [System.Diagnostics.ProcessWindowStyle]::Hidden
  $process = [System.Diagnostics.Process]::Start($startInfo)

  Set-Content -Path $PidPath -Value $process.Id -Encoding ASCII
  Write-Step "$Name launched with PID $($process.Id)."
  return $process
}

$startedProcesses = @()

try {
  New-Item -ItemType Directory -Force -Path $LogDir | Out-Null

  if (-not (Test-Path (Join-Path $Root "package.json"))) {
    throw "package.json was not found under $Root."
  }
  if (-not (Test-Path (Join-Path $Root "node_modules"))) {
    throw "node_modules was not found. Run npm install first."
  }
  if (-not (Test-Path (Join-Path $BackendDir "pom.xml"))) {
    throw "backend\pom.xml was not found."
  }

  Require-Command "npm.cmd" | Out-Null
  Require-Command "mvn.cmd" | Out-Null

  Clear-StalePid $BackendPidFile
  Clear-StalePid $FrontendPidFile
  Assert-PortFree "backend" $BackendPort
  Assert-PortFree "frontend" $FrontendPort

  if ($UseMysql) {
    Write-Step "Backend will use backend\src\main\resources\application.yml datasource settings."
    Set-Content -Path $BackendRunner -Encoding ASCII -Value @(
      "@echo off",
      "cd /d `"$BackendDir`"",
      "mvn.cmd spring-boot:run >> `"$BackendOut`" 2>> `"$BackendErr`""
    )
  } else {
    Write-Step "Backend will use local H2 dev database. Set USE_MYSQL=1 to use MySQL from application.yml."
    Set-Content -Path $BackendRunner -Encoding ASCII -Value @(
      "@echo off",
      "cd /d `"$BackendDir`"",
      "set `"SPRING_DATASOURCE_URL=jdbc:h2:file:./target/dev/amber-studio;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1`"",
      "set `"SPRING_DATASOURCE_DRIVER_CLASS_NAME=org.h2.Driver`"",
      "set `"SPRING_DATASOURCE_USERNAME=sa`"",
      "set `"SPRING_DATASOURCE_PASSWORD=sa`"",
      "set `"SPRING_JPA_HIBERNATE_DDL_AUTO=update`"",
      "set `"SPRING_JPA_DATABASE_PLATFORM=org.hibernate.dialect.H2Dialect`"",
      "set `"SPRING_FLYWAY_ENABLED=false`"",
      "mvn.cmd spring-boot:run >> `"$BackendOut`" 2>> `"$BackendErr`""
    )
  }

  Set-Content -Path $FrontendRunner -Encoding ASCII -Value @(
    "@echo off",
    "cd /d `"$Root`"",
    "npm.cmd run dev:h5 >> `"$FrontendOut`" 2>> `"$FrontendErr`""
  )

  $backend = Start-Runner "backend" $BackendRunner $BackendDir $BackendOut $BackendErr $BackendPidFile
  $startedProcesses += $backend
  if (-not (Wait-ForPort "backend" $BackendPort 120 $backend $BackendOut $BackendErr)) {
    throw "Backend did not start on port $BackendPort. See logs in $LogDir."
  }

  $frontend = Start-Runner "frontend" $FrontendRunner $Root $FrontendOut $FrontendErr $FrontendPidFile
  $startedProcesses += $frontend
  if (-not (Wait-ForPort "frontend" $FrontendPort 90 $frontend $FrontendOut $FrontendErr)) {
    throw "Frontend did not start on port $FrontendPort. See logs in $LogDir."
  }

  Write-Host ""
  Write-Host "[OK] Backend:  http://127.0.0.1:8080"
  Write-Host "[OK] Frontend: http://127.0.0.1:5174/#/"
  Write-Host "[OK] Logs:     $LogDir"
  exit 0
} catch {
  Write-Host "[ERROR] $($_.Exception.Message)" -ForegroundColor Red
  foreach ($process in $startedProcesses) {
    Stop-ProcessTree $process.Id
  }
  Remove-Item $BackendPidFile, $FrontendPidFile -Force -ErrorAction SilentlyContinue
  exit 1
}
