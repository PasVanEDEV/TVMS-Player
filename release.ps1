# Release script for Windows (CLAUDE.md section 16). Two phases, each only after the maintainer's OK in the chat:
#   .\release.ps1 1.5.31            prepare: raise the version, CHANGELOG section, unit tests, release build, Lint,
#                                   APK version and signature check, start check in the emulator, local commit
#   .\release.ps1 1.5.31 -Publish   publish: push, update.json, GitHub release with the three assets, link and CI checks
#   .\release.ps1 1.5.31 -DryRun    prepare checks on the current version without changing or committing anything
# The release notes docs/release-notes/vX.Y.Z.md must exist before the prepare phase (CLAUDE.md section 18).
# Works in Windows PowerShell 5.1. Do not run it while Android Studio syncs or builds (Windows file locks).
# Never prints the values of keystore.properties; signing happens in Gradle.
param(
    [Parameter(Mandatory = $true)][string]$Version,
    [switch]$Publish,
    [switch]$DryRun
)

$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot

$Repo = 'PasVanEDEV/TVMS-Player'
$Mirror = 'PasVanEDEV/TVMS-Streamer'
$Package = 'com.pasvanedev.tvmsstreamer'
$Digest = '14ff52508dfb47fad5d5bace51740224327e26ff749af7e0b9aca8e5422d3921'
$KnownLintErrors = 0
$Apk = 'app\build\outputs\apk\release\app-release.apk'
$Notes = "docs\release-notes\v$Version.md"
$CoAuthor = 'Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>'

function Step([string]$t) { Write-Host ''; Write-Host "== $t" -ForegroundColor Cyan }
function Fail([string]$t) { Write-Host "FAILED: $t" -ForegroundColor Red; exit 1 }
function Ok([string]$t) { Write-Host "OK: $t" -ForegroundColor Green }

if ($Version -notmatch '^\d+\.\d+\.\d+$') { Fail "version must look like 1.5.31, got '$Version'" }

# SDK tools (sdk.dir from local.properties, else the Android Studio default)
$Sdk = Join-Path $env:LOCALAPPDATA 'Android\Sdk'
if (Test-Path 'local.properties') {
    $line = Get-Content 'local.properties' | Where-Object { $_ -match '^sdk\.dir=' } | Select-Object -First 1
    if ($line) { $Sdk = ($line -replace '^sdk\.dir=', '') -replace '\\:', ':' -replace '\\\\', '\' }
}
$Adb = Join-Path $Sdk 'platform-tools\adb.exe'
$Aapt = Join-Path $Sdk 'build-tools\36.0.0\aapt2.exe'
$ApkSigner = Join-Path $Sdk 'build-tools\36.0.0\apksigner.bat'
$GitBash = 'C:\Program Files\Git\bin\bash.exe'

# Runs a native tool and returns its output lines (stdout and stderr). Java tools such as apksigner print warnings on
# stderr, which Windows PowerShell 5.1 turns into errors under ErrorActionPreference Stop.
function Invoke-Tool([scriptblock]$cmd) {
    $old = $ErrorActionPreference; $ErrorActionPreference = 'Continue'
    try { return @(& $cmd 2>&1 | ForEach-Object { "$_" }) } finally { $ErrorActionPreference = $old }
}

function Get-GradleVersion {
    $g = Get-Content 'app\build.gradle.kts' -Raw
    $code = [int]([regex]::Match($g, 'versionCode\s*=\s*(\d+)').Groups[1].Value)
    $name = [regex]::Match($g, 'versionName\s*=\s*"([^"]+)"').Groups[1].Value
    return @{ Code = $code; Name = $name }
}

function Get-Highlights {
    # First four bullet lines under "## Highlights", joined with a middle dot (the notes of update.json and the update dialog)
    $lines = Get-Content $Notes -Encoding UTF8
    $in = $false; $out = @()
    foreach ($l in $lines) {
        if ($l -match '^## ') { if ($in) { break }; $in = ($l -match '^## Highlights') ; continue }
        if ($in -and $l -match '^- (.+)$') { $out += $Matches[1].Trim() }
    }
    return (($out | Select-Object -First 4) -join (' ' + [char]0x00B7 + ' '))
}

function Test-Apk([string]$name, [int]$code) {
    $badge = (Invoke-Tool { & $Aapt dump badging $Apk } | Where-Object { $_ -match "^package:" } | Select-Object -First 1)
    if ($badge -notmatch "name='$Package' versionCode='$code' versionName='$([regex]::Escape($name))'") { Fail "APK is not $name ($code): $badge" }
    Ok "APK $name ($code)"
    $certs = (Invoke-Tool { & $ApkSigner verify --print-certs $Apk }) -join "`n"
    if ($certs -notmatch "SHA-256 digest: $Digest") { Fail 'APK signature digest does not match the release key' }
    Ok 'signature digest 14ff5250...3921'
}

$v = Get-GradleVersion

# ---------------------------------------------------------------- Publish phase
if ($Publish) {
    if ($DryRun) { Fail '-Publish and -DryRun together make no sense' }
    if ($v.Name -ne $Version) { Fail "app\build.gradle.kts is at $($v.Name); run the prepare phase for $Version first" }
    $head = (git log -1 --format=%s)
    if ($head -ne "Release $Version (versionCode $($v.Code))") { Fail "last commit is '$head', expected the release commit of $Version" }
    if ((git status --porcelain) -ne $null) { Fail 'working tree has uncommitted changes' }
    if (-not (Test-Path $Apk)) { Fail "no release APK at $Apk" }
    Step 'APK check'
    Test-Apk $Version $v.Code

    Step 'Push'
    # git prints progress and line-ending warnings on stderr; Invoke-Tool keeps them from stopping the script
    Invoke-Tool { git push origin main } | ForEach-Object { Write-Host $_ }
    if ($LASTEXITCODE -ne 0) { Fail 'git push' }

    Step 'Assets and update.json'
    $dist = Join-Path $env:TEMP "tvms-release-$Version"
    if (Test-Path $dist) { Remove-Item -Recurse -Force $dist }
    New-Item -ItemType Directory -Force $dist | Out-Null
    Copy-Item $Apk (Join-Path $dist 'TVMS-Player.apk')
    Copy-Item $Apk (Join-Path $dist 'TVMS-Streamer.apk')   # same APK: the old Downloader link keeps working
    $sha = (Get-FileHash -Algorithm SHA256 (Join-Path $dist 'TVMS-Player.apk')).Hash.ToLower()
    $hl = Get-Highlights
    if ($hl.Length -gt 300) { Fail "highlights are $($hl.Length) characters (max 300)" }
    $json = [ordered]@{ versionCode = $v.Code; versionName = $Version; apk = 'TVMS-Player.apk'; sha256 = $sha; minSupportedCode = 0; mandatory = $false; notes = $hl } | ConvertTo-Json
    [IO.File]::WriteAllText((Join-Path $dist 'update.json'), $json + "`n", (New-Object Text.UTF8Encoding $false))
    Ok "update.json (sha256 $($sha.Substring(0, 8))..., notes $($hl.Length) characters)"

    Step 'GitHub release'
    gh release create "v$Version" -R $Repo --target main --title "TVMS Player $Version" --notes-file $Notes `
        (Join-Path $dist 'TVMS-Player.apk') (Join-Path $dist 'update.json') (Join-Path $dist 'TVMS-Streamer.apk')
    if ($LASTEXITCODE -ne 0) { Fail 'gh release create' }

    Step 'Checks'
    foreach ($r in @($Repo, $Mirror)) {
        $u = Invoke-RestMethod -Uri "https://github.com/$r/releases/latest/download/update.json" -TimeoutSec 60
        if ($u.versionName -ne $Version -or $u.sha256 -ne $sha) { Fail "$r update.json shows $($u.versionName)" }
        foreach ($a in @('TVMS-Player.apk', 'TVMS-Streamer.apk')) {
            $code = (& curl.exe -sL -o NUL -m 120 -w '%{http_code}' "https://github.com/$r/releases/latest/download/$a")
            if ($code -ne '200') { Fail "$r $a answered $code" }
        }
        Ok "${r}: update.json $Version, both APK links 200"
    }
    $run = (gh run list -R $Repo --limit 1 --json databaseId -q '.[0].databaseId')
    gh run watch $run -R $Repo --exit-status | Out-Null
    if ($LASTEXITCODE -ne 0) { Fail "CI run $run is not green" }
    Ok "CI run $run green"
    Write-Host ''
    Write-Host "Released: https://github.com/$Repo/releases/tag/v$Version" -ForegroundColor Green
    exit 0
}

# ---------------------------------------------------------------- Prepare phase (or dry run)
Step 'Start state'
if ((git rev-parse --abbrev-ref HEAD) -ne 'main') { Fail 'not on main' }
if (-not (Test-Path $Notes)) { Fail "release notes missing: $Notes" }
# Only the release notes may be uncommitted (they are written just before the release)
$dirty = @(git status --porcelain | Where-Object { $_ -notmatch [regex]::Escape("docs/release-notes/v$Version.md") })
if ($dirty.Count -gt 0) {
    if ($DryRun) { Write-Host "Dry run with uncommitted changes ($($dirty.Count) files)" -ForegroundColor Yellow }
    else { Fail ("uncommitted changes besides the release notes:`n" + ($dirty -join "`n")) }
}

if ($DryRun) {
    $name = $v.Name; $code = $v.Code
    Ok "dry run on the current version $name ($code): nothing is changed or committed"
} else {
    if ($v.Name -eq $Version) { Fail "app\build.gradle.kts is already at $Version" }
    $name = $Version; $code = $v.Code + 1
    Step "Version $($v.Name) ($($v.Code)) -> $name ($code)"
    $g = Get-Content 'app\build.gradle.kts' -Raw -Encoding UTF8   # without it PS 5.1 reads ANSI and the write garbles non-ASCII
    $g = $g -replace "versionCode = $($v.Code)", "versionCode = $code" -replace "versionName = `"$([regex]::Escape($v.Name))`"", "versionName = `"$name`""
    [IO.File]::WriteAllText((Resolve-Path 'app\build.gradle.kts'), $g, (New-Object Text.UTF8Encoding $false))
    $c = Get-Content 'CHANGELOG.md' -Raw -Encoding UTF8
    $nl = if ($c -match "`r`n") { "`r`n" } else { "`n" }
    if ($c -notmatch '## Unreleased') { Fail 'CHANGELOG.md has no "## Unreleased" section' }
    $c = ([regex]'## Unreleased\r?\n').Replace($c, "## Unreleased$nl$nl## $name (versionCode $code)$nl", 1)
    [IO.File]::WriteAllText((Resolve-Path 'CHANGELOG.md'), $c, (New-Object Text.UTF8Encoding $false))
    Ok 'build.gradle.kts and CHANGELOG.md'
}

Step 'Release notes'
$hl = Get-Highlights
if ($hl.Length -gt 300) { Fail "highlights are $($hl.Length) characters (max 300)" }
if (Test-Path $GitBash) {
    & $GitBash .claude/scripts/check-release-notes.sh ($Notes -replace '\\', '/')
    if ($LASTEXITCODE -ne 0) { Fail 'release notes check' }
} else { Write-Host "Git Bash not found: notes check skipped" -ForegroundColor Yellow }
Ok "highlights $($hl.Length) of 300 characters"

Step 'Unit tests, release build, Lint'
if (Test-Path $Adb) { Invoke-Tool { & $Adb forward --remove-all } | Out-Null }   # the phone-server tests bind ports 8765-8775
& .\gradlew.bat testDebugUnitTest assembleRelease lintRelease --console=plain -q
$gradleExit = $LASTEXITCODE
$tests = 0; $failed = 0
foreach ($f in Get-ChildItem 'app\build\test-results\testDebugUnitTest\*.xml') {
    [xml]$x = Get-Content $f.FullName
    $tests += [int]$x.testsuite.tests; $failed += [int]$x.testsuite.failures + [int]$x.testsuite.errors
}
if ($failed -gt 0) { Fail "$failed of $tests unit tests failed" }
[xml]$lint = Get-Content 'app\build\reports\lint-results-release.xml'
$lintErrors = @($lint.issues.issue | Where-Object { $_.severity -eq 'Error' -or $_.severity -eq 'Fatal' }).Count
if ($lintErrors -ne $KnownLintErrors) { Fail "Lint: $lintErrors errors (expected $KnownLintErrors), see app\build\reports\lint-results-release.html" }
if ($gradleExit -ne 0) { Fail "Gradle ended with exit code $gradleExit" }
Ok "$tests unit tests green, Lint $lintErrors errors"

Step 'APK'
Test-Apk $name $code
# T-085: largest app methods (Android leaves methods above ~10,000 code units uncompiled); a warning, not a stop
if (Test-Path $GitBash) {
    $sizes = Invoke-Tool { & $GitBash .claude/scripts/method-sizes.sh $Apk.Replace('\', '/') 10000 3 }
    $sizes | ForEach-Object { Write-Host "  $_" }
    if (($sizes -join ' ') -match 'app method\(s\) above') { Write-Host 'Warning: an app method is above 10,000 code units (T-085)' -ForegroundColor Yellow }
}

Step 'Start check in the emulator'
$serial = $null
if (Test-Path $Adb) { foreach ($l in (Invoke-Tool { & $Adb devices })) { if ($l -match '^(emulator-\d+)\s+device$') { $serial = $Matches[1]; break } } }
if ($serial) {
    $had = (Invoke-Tool { & $Adb -s $serial shell pm list packages $Package }) -match "package:$([regex]::Escape($Package))$"
    if ($had) { Write-Host "A release app is already installed in the emulator: start check skipped (it is left alone)" -ForegroundColor Yellow }
    else {
        Invoke-Tool { & $Adb -s $serial shell am force-stop "$Package.test" } | Out-Null
        Invoke-Tool { & $Adb -s $serial install $Apk } | Out-Null
        Invoke-Tool { & $Adb -s $serial logcat -c -b crash } | Out-Null
        Invoke-Tool { & $Adb -s $serial shell am start -n "$Package/com.ipvio.stream.MainActivity" } | Out-Null
        Start-Sleep -Seconds 10
        $procId = (Invoke-Tool { & $Adb -s $serial shell pidof $Package }) -join ''
        $crash = (Invoke-Tool { & $Adb -s $serial logcat -d -b crash }) -join "`n"
        Invoke-Tool { & $Adb -s $serial uninstall $Package } | Out-Null   # never leave a release app next to the debug app (CLAUDE.md section 3)
        if (-not $procId -or $crash -match $Package) { Fail 'release app did not start cleanly in the emulator' }
        Ok "started in $serial (pid $procId) and removed again"
    }
} else { Write-Host 'No emulator running: start check skipped' -ForegroundColor Yellow }

if ($DryRun) { Write-Host ''; Write-Host 'Dry run finished: nothing changed.' -ForegroundColor Green; exit 0 }

Step 'Commit'
Invoke-Tool { git add -A } | Out-Null   # LF/CRLF warnings on stderr must not stop the script
$msgFile = Join-Path $env:TEMP "tvms-release-msg-$Version.txt"
[IO.File]::WriteAllText($msgFile, "Release $name (versionCode $code)`n`nRelease notes: docs/release-notes/v$name.md`n`n$CoAuthor`n", (New-Object Text.UTF8Encoding $false))
Invoke-Tool { git commit -q -F $msgFile } | ForEach-Object { Write-Host $_ }
Remove-Item $msgFile
if ($LASTEXITCODE -ne 0) { Fail 'git commit' }
Ok (git log -1 --oneline)
Write-Host ''
Write-Host "Prepared $name ($code). Publish only after the maintainer's OK: .\release.ps1 $name -Publish" -ForegroundColor Green
