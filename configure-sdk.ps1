$ErrorActionPreference = "Stop"

$candidates = @(
    $env:ANDROID_HOME,
    $env:ANDROID_SDK_ROOT,
    (Join-Path $env:LOCALAPPDATA "Android\Sdk")
) | Where-Object { -not [string]::IsNullOrWhiteSpace($_) }

$sdk = $candidates | Where-Object { Test-Path $_ } | Select-Object -First 1
if (-not $sdk) {
    Write-Host "Android SDK nao encontrado." -ForegroundColor Red
    Write-Host "Abra Android Studio > SDK Manager e confira Android SDK Location."
    exit 1
}

$normalized = $sdk -replace '\\', '/'
Set-Content -Path (Join-Path (Get-Location) "local.properties") -Value "sdk.dir=$normalized" -Encoding ASCII
Write-Host "Android SDK configurado:" -ForegroundColor Green
Write-Host $sdk
Write-Host "Arquivo criado: local.properties"
