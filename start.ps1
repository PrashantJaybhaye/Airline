[CmdletBinding()]
param(
    [ValidateSet('auto', 'local', 'mysql')]
    [string]$Mode = 'auto',
    [switch]$NoBrowser,
    [switch]$Test
)

$ErrorActionPreference = 'Stop'

$RootDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$BackendDir = Join-Path $RootDir 'backend'
$FrontendDir = Join-Path $RootDir 'frontend'
$LogDir = Join-Path $RootDir '.logs'

function Get-JavaMajorVersion {
    param([string]$JavaExe)
    if (-not (Test-Path $JavaExe)) { return 0 }
    try {
        $prevPref = $ErrorActionPreference
        $ErrorActionPreference = 'Continue'
        $out = & $JavaExe -version 2>&1 | Out-String
        $ErrorActionPreference = $prevPref
        if ($out -match 'version\s+"(\d+)(?:\.(\d+))?') {
            $major = [int]$Matches[1]
            if ($major -eq 1 -and $Matches[2]) { return [int]$Matches[2] }
            return $major
        }
    } catch {}
    return 0
}

function Resolve-Java21Home {
    $candidates = New-Object System.Collections.Generic.List[string]
    if ($env:JAVA_HOME) { $candidates.Add($env:JAVA_HOME) }

    $searchRoots = @(
        'C:\Program Files\Java',
        'C:\Program Files\Eclipse Adoptium',
        'C:\Program Files\Microsoft',
        (Join-Path $env:USERPROFILE '.jdks')
    )

    foreach ($root in $searchRoots) {
        if (Test-Path $root) {
            Get-ChildItem -Path $root -Directory -ErrorAction SilentlyContinue |
                Sort-Object Name -Descending |
                ForEach-Object { $candidates.Add($_.FullName) }
        }
    }

    foreach ($dir in $candidates) {
        $javaExe = Join-Path $dir 'bin\java.exe'
        if ((Get-JavaMajorVersion $javaExe) -ge 21) {
            return $dir
        }
    }

    $pathJava = Get-Command java -ErrorAction SilentlyContinue
    if ($pathJava -and (Get-JavaMajorVersion $pathJava.Source) -ge 21) {
        return (Split-Path -Parent (Split-Path -Parent $pathJava.Source))
    }

    throw "JDK 21+ is required but was not found. Install JDK 21 or set JAVA_HOME."
}

function Resolve-MavenCmd {
    $mvnw = Join-Path $BackendDir 'mvnw.cmd'
    if (Test-Path $mvnw) { return $mvnw }

    $pathMvn = Get-Command mvn.cmd, mvn -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($pathMvn) { return $pathMvn.Source }

    $wrapperCache = Join-Path $env:USERPROFILE '.m2\wrapper\dists'
    if (Test-Path $wrapperCache) {
        $cached = Get-ChildItem -Path $wrapperCache -Recurse -Filter 'mvn.cmd' -ErrorAction SilentlyContinue |
            Sort-Object FullName -Descending |
            Select-Object -First 1
        if ($cached) { return $cached.FullName }
    }

    $jetbrainsDir = 'C:\Program Files\JetBrains'
    if (Test-Path $jetbrainsDir) {
        $bundled = Get-ChildItem -Path $jetbrainsDir -Recurse -Filter 'mvn.cmd' -ErrorAction SilentlyContinue |
            Select-Object -First 1
        if ($bundled) { return $bundled.FullName }
    }

    throw "Maven (mvn) was not found in PATH, .m2 wrapper cache, or IntelliJ IDEA."
}

function Test-TcpPort {
    param(
        [int]$Port,
        [int]$TimeoutMs = 400
    )
    foreach ($addr in @('127.0.0.1', '::1')) {
        $ip = [System.Net.IPAddress]::Parse($addr)
        $client = New-Object System.Net.Sockets.TcpClient($ip.AddressFamily)
        try {
            $iar = $client.BeginConnect($ip, $Port, $null, $null)
            $connected = $iar.AsyncWaitHandle.WaitOne($TimeoutMs, $false)
            if ($connected) {
                $client.EndConnect($iar)
                return $true
            }
        } catch {
        } finally {
            $client.Dispose()
        }
    }
    return $false
}

function Stop-ProcessTree {
    param([System.Diagnostics.Process]$Process)
    if ($null -eq $Process) { return }
    try {
        if (-not $Process.HasExited) {
            & taskkill.exe /PID $Process.Id /T /F 2>&1 | Out-Null
        }
    } catch {}
}

$javaHome = Resolve-Java21Home
$env:JAVA_HOME = $javaHome
$env:PATH = "$javaHome\bin;$env:PATH"

$mvnCmd = Resolve-MavenCmd
$npmCmd = (Get-Command npm.cmd -ErrorAction Stop).Source

$effectiveMode = $Mode
if ($Mode -eq 'auto') {
    if (Test-TcpPort -Port 3306) {
        $effectiveMode = 'mysql'
    } else {
        $effectiveMode = 'local'
    }
}

Write-Host "Using JAVA_HOME : $javaHome" -ForegroundColor DarkGray
Write-Host "Using Maven     : $mvnCmd" -ForegroundColor DarkGray
Write-Host "Database mode   : $effectiveMode" -ForegroundColor Cyan

if ($Test) {
    Push-Location $BackendDir
    try {
        if ($effectiveMode -eq 'local') {
            & $mvnCmd test '-Dspring.profiles.active=local'
        } else {
            & $mvnCmd test
        }
        exit $LASTEXITCODE
    } finally {
        Pop-Location
    }
}

if (Test-TcpPort -Port 8080) {
    throw "Port 8080 is already in use. Stop the existing backend process and try again."
}
if (Test-TcpPort -Port 5173) {
    throw "Port 5173 is already in use. Stop the existing frontend process and try again."
}

if (-not (Test-Path (Join-Path $FrontendDir 'node_modules'))) {
    Write-Host "Installing frontend dependencies (npm install)..." -ForegroundColor Yellow
    Push-Location $FrontendDir
    try {
        & $npmCmd install
        if ($LASTEXITCODE -ne 0) { throw "npm install failed." }
    } finally {
        Pop-Location
    }
}

New-Item -ItemType Directory -Path $LogDir -Force | Out-Null
$backendOutLog = Join-Path $LogDir 'backend.log'
$backendErrLog = Join-Path $LogDir 'backend.err.log'
$frontendOutLog = Join-Path $LogDir 'frontend.log'
$frontendErrLog = Join-Path $LogDir 'frontend.err.log'

$mvnArgs = @('spring-boot:run')
if ($effectiveMode -eq 'local') {
    $mvnArgs += '-Dspring-boot.run.profiles=local'
}

$backendProc = $null
$frontendProc = $null

try {
    Write-Host "Starting Spring Boot backend (API on port 8080)..." -ForegroundColor Yellow
    $backendProc = Start-Process -FilePath $mvnCmd `
        -ArgumentList $mvnArgs `
        -WorkingDirectory $BackendDir `
        -RedirectStandardOutput $backendOutLog `
        -RedirectStandardError $backendErrLog `
        -WindowStyle Hidden `
        -PassThru

    Write-Host "Starting Vite frontend on http://localhost:5173 ..." -ForegroundColor Yellow
    $frontendProc = Start-Process -FilePath $npmCmd `
        -ArgumentList @('run', 'dev') `
        -WorkingDirectory $FrontendDir `
        -RedirectStandardOutput $frontendOutLog `
        -RedirectStandardError $frontendErrLog `
        -WindowStyle Hidden `
        -PassThru

    $deadline = (Get-Date).AddSeconds(90)
    $backendReady = $false
    $frontendReady = $false

    while ((Get-Date) -lt $deadline) {
        if ($backendProc.HasExited) {
            Write-Host "Backend exited early (code $($backendProc.ExitCode)). Last log lines:" -ForegroundColor Red
            if (Test-Path $backendOutLog) { Get-Content $backendOutLog -Tail 30 }
            if (Test-Path $backendErrLog) { Get-Content $backendErrLog -Tail 20 }
            exit 1
        }
        if ($frontendProc.HasExited) {
            Write-Host "Frontend exited early (code $($frontendProc.ExitCode)). Last log lines:" -ForegroundColor Red
            if (Test-Path $frontendOutLog) { Get-Content $frontendOutLog -Tail 30 }
            if (Test-Path $frontendErrLog) { Get-Content $frontendErrLog -Tail 20 }
            exit 1
        }

        if (-not $backendReady) { $backendReady = Test-TcpPort -Port 8080 }
        if (-not $frontendReady) { $frontendReady = Test-TcpPort -Port 5173 }

        if ($backendReady -and $frontendReady) { break }
        Start-Sleep -Milliseconds 500
    }

    if (-not ($backendReady -and $frontendReady)) {
        Write-Host "Timed out waiting for servers. Check logs in $LogDir" -ForegroundColor Red
        exit 1
    }

    Write-Host ""
    Write-Host "Airline Management System is running!" -ForegroundColor Green
    Write-Host "  Open App : http://localhost:5173  <-- Open this in your browser" -ForegroundColor Cyan
    Write-Host "  API Base : http://localhost:8080/api"
    if ($effectiveMode -eq 'local') {
        Write-Host "  DB Mode  : Embedded local H2 (MySQL mode) - Login: admin / admin"
    } else {
        Write-Host "  DB Mode  : MySQL (localhost:3306/airlinemanagementsystem)"
    }
    Write-Host "  Logs     : $LogDir"
    Write-Host ""
    Write-Host "Press Ctrl+C to stop both servers." -ForegroundColor DarkGray

    if (-not $NoBrowser) {
        Start-Process 'http://localhost:5173' | Out-Null
    }

    while (-not $backendProc.HasExited -and -not $frontendProc.HasExited) {
        Start-Sleep -Seconds 1
    }
} finally {
    Write-Host "`nStopping servers..." -ForegroundColor Yellow
    Stop-ProcessTree $frontendProc
    Stop-ProcessTree $backendProc
}
