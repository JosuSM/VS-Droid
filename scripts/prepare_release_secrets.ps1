param(
    [string]$KeystorePath = "vs_droid_release.keystore",
    [string]$Alias = "vsdroid",
    [string]$StorePassword = ""
)

Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"

if (-not (Test-Path $KeystorePath)) {
    throw "Keystore not found: $KeystorePath"
}

$bytes = [System.IO.File]::ReadAllBytes((Resolve-Path $KeystorePath))
$base64 = [Convert]::ToBase64String($bytes)

Write-Host "=== GitHub Secret Value ==="
Write-Host "ANDROID_KEYSTORE_BASE64"
Write-Host ""
Write-Host $base64
Write-Host ""

Write-Host "=== Next Secrets to Set Manually ==="
Write-Host "ANDROID_KEYSTORE_PASSWORD"
Write-Host "ANDROID_KEY_ALIAS"
Write-Host "ANDROID_KEY_PASSWORD"
Write-Host ""
Write-Host "Current alias suggestion: $Alias"

if (-not [string]::IsNullOrWhiteSpace($StorePassword)) {
    $tmpOut = New-TemporaryFile
    try {
        & keytool -list -v -keystore $KeystorePath -storepass $StorePassword -alias $Alias 2>&1 | Out-File -FilePath $tmpOut -Encoding utf8
        Write-Host ""
        Write-Host "=== Fingerprints (from keytool) ==="
        Get-Content $tmpOut | Select-String "SHA1:|SHA-1:|SHA256:|SHA-256:|MD5:" | ForEach-Object { $_.Line }
    } finally {
        Remove-Item $tmpOut -Force -ErrorAction SilentlyContinue
    }
} else {
    Write-Host ""
    Write-Host "Tip: pass -StorePassword to also print fingerprints."
}
