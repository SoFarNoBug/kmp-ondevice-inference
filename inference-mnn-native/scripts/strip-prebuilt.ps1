# Strip debug info from prebuilt arm64 .so (llvm-strip --strip-debug).
# Idempotent. Does not download. Keeps a copy under prebuilt/jniLibs/.unstripped/ if missing.
$ErrorActionPreference = "Stop"

$nativeRoot = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
$abiDir = Join-Path $nativeRoot "android\prebuilt\jniLibs\arm64-v8a"
$backupDir = Join-Path $abiDir ".unstripped"

function Resolve-LlvmStrip {
    $ndkDir = $env:ANDROID_NDK_HOME
    if (-not $ndkDir) {
        $props = Join-Path (Resolve-Path (Join-Path $nativeRoot "..\..")).Path "local.properties"
        if (Test-Path $props) {
            Get-Content $props | ForEach-Object {
                if ($_ -match '^\s*ndk\.dir\s*=\s*(.+)\s*$') { $ndkDir = $Matches[1].Trim() -replace '\\\\', '\' }
            }
        }
    }
    if (-not $ndkDir -or -not (Test-Path $ndkDir)) {
        throw "NDK not found. Set ndk.dir in local.properties or ANDROID_NDK_HOME."
    }
    $candidates = @(
        (Join-Path $ndkDir "toolchains\llvm\prebuilt\windows-x86_64\bin\llvm-strip.exe"),
        (Join-Path $ndkDir "toolchains\llvm\prebuilt\windows-x86_64\bin\llvm-strip"),
        (Join-Path $ndkDir "toolchains\llvm\prebuilt\darwin-x86_64\bin\llvm-strip"),
        (Join-Path $ndkDir "toolchains\llvm\prebuilt\darwin-arm64\bin\llvm-strip"),
        (Join-Path $ndkDir "toolchains\llvm\prebuilt\linux-x86_64\bin\llvm-strip")
    )
    foreach ($c in $candidates) {
        if (Test-Path $c) { return $c }
    }
    throw "llvm-strip not found under NDK: $ndkDir"
}

if (-not (Test-Path $abiDir)) {
    Write-Host "MISSING: $abiDir"
    exit 1
}

$strip = Resolve-LlvmStrip
Write-Host "strip: $strip"
New-Item -ItemType Directory -Force -Path $backupDir | Out-Null

Get-ChildItem $abiDir -Filter "*.so" -File | ForEach-Object {
    $before = $_.Length
    $bak = Join-Path $backupDir $_.Name
    if (-not (Test-Path $bak)) {
        Copy-Item $_.FullName $bak -Force
        Write-Host "backup: $($_.Name)"
    }
    & $strip --strip-debug $_.FullName
    if ($LASTEXITCODE -ne 0) { throw "strip failed: $($_.Name)" }
    $after = (Get-Item $_.FullName).Length
    Write-Host ("{0}: {1:N2} MB -> {2:N2} MB" -f $_.Name, ($before / 1MB), ($after / 1MB))
}

Write-Host "strip-debug done. Unstripped copies (if first run): $backupDir"
exit 0
