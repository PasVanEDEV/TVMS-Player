# Local dev loop for Windows (counterpart of dev.sh): start the Google TV emulator (if needed), build the debug APK,
# install and launch it, and forward the app's phone/portal port.
# Usage: .\dev.ps1          build + install + start
#        .\dev.ps1 stop     shut down the emulator
# Works in Windows PowerShell 5.1. Do not run it while Android Studio syncs or builds (Windows file locks).
param([string]$Action = '')

$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot

$Avd = 'GoogleTV_34'
$App = 'com.pasvanedev.tvmsstreamer.test/com.ipvio.stream.MainActivity'

# SDK: sdk.dir from local.properties, else the Android Studio default.
$Sdk = Join-Path $env:LOCALAPPDATA 'Android\Sdk'
if (Test-Path 'local.properties') {
    $line = Get-Content 'local.properties' | Where-Object { $_ -match '^sdk\.dir=' } | Select-Object -First 1
    if ($line) { $Sdk = ($line -replace '^sdk\.dir=', '') -replace '\\:', ':' -replace '\\\\', '\' }
}
$Adb = Join-Path $Sdk 'platform-tools\adb.exe'
$Emulator = Join-Path $Sdk 'emulator\emulator.exe'
if (-not (Test-Path $Adb)) { throw "adb not found: $Adb" }

function Get-EmulatorSerial {
    # First running emulator in state "device". A network device (e.g. the Streamer) is ignored.
    $out = & $Adb devices
    foreach ($l in $out) { if ($l -match '^(emulator-\d+)\s+device$') { return $Matches[1] } }
    return $null
}

function Invoke-Adb {
    param([string[]]$AdbArgs)
    & $Adb @AdbArgs
    if ($LASTEXITCODE -ne 0) { throw "adb $($AdbArgs -join ' ') failed (exit $LASTEXITCODE)" }
}

if ($Action -eq 'stop') {
    $serial = Get-EmulatorSerial
    if ($serial) { Invoke-Adb @('-s', $serial, 'emu', 'kill') } else { Write-Host 'No emulator running.' }
    exit 0
}

$serial = Get-EmulatorSerial
if (-not $serial) {
    Write-Host "Starting emulator $Avd..."
    Start-Process -FilePath $Emulator -WindowStyle Hidden `
        -ArgumentList @('-avd', $Avd, '-no-snapshot-save', '-gpu', 'host', '-dns-server', '1.1.1.1,8.8.8.8')
    $deadline = (Get-Date).AddMinutes(5)
    while (-not $serial) {
        if ((Get-Date) -gt $deadline) { throw "Emulator $Avd did not appear within 5 minutes." }
        Start-Sleep -Seconds 2
        $serial = Get-EmulatorSerial
    }
    while ((& $Adb -s $serial shell getprop sys.boot_completed) -ne '1') {
        if ((Get-Date) -gt $deadline) { throw "Emulator $Avd did not finish booting within 5 minutes." }
        Start-Sleep -Seconds 2
    }
}

& .\gradlew.bat assembleDebug --console=plain -q
if ($LASTEXITCODE -ne 0) { throw "Gradle build failed (exit $LASTEXITCODE)" }

Invoke-Adb @('-s', $serial, 'install', '-r', 'app\build\outputs\apk\debug\app-debug.apk')
Invoke-Adb @('-s', $serial, 'shell', 'am', 'start', '-S', '-n', $App)
# Phone page and portal of the app: http://127.0.0.1:8765/ on this PC.
# Remove the forward (adb forward --remove-all) before unit tests.
Invoke-Adb @('-s', $serial, 'forward', 'tcp:8765', 'tcp:8765') | Out-Null
Write-Host "Running in the emulator ($serial). Portal: http://127.0.0.1:8765/"
