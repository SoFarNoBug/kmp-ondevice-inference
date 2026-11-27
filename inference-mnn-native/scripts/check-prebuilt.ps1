# Validates local MNN prebuilt layout. Does not download.
$ErrorActionPreference = "Stop"
$nativeRoot = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
$include = Join-Path $nativeRoot "android\prebuilt\include\llm\llm.hpp"
$lib = Join-Path $nativeRoot "android\prebuilt\jniLibs\arm64-v8a\libMNN.so"

$ok = $true
if (-not (Test-Path $include)) {
    Write-Host "MISSING: $include"
    $ok = $false
} else {
    Write-Host "OK: $include"
}
if (-not (Test-Path $lib)) {
    Write-Host "MISSING: $lib"
    $ok = $false
} else {
    Write-Host "OK: $lib"
}

if (-not $ok) {
    Write-Host ""
    Write-Host "Place MNN LLM headers + libMNN.so per inference-mnn-native/README.md"
    exit 1
}
Write-Host "prebuilt layout looks ready."
exit 0
