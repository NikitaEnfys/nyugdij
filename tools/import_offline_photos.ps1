param(
    [Parameter(Mandatory = $true)]
    [string]$ZipPath
)

$ErrorActionPreference = "Stop"

$RepoRoot = Resolve-Path (Join-Path $PSScriptRoot "..")
$Target = Join-Path $RepoRoot "app\src\main\assets\photos"
$Temp = Join-Path $env:TEMP ("nyugdij-photos-" + [Guid]::NewGuid().ToString("N"))

if (-not (Test-Path $ZipPath)) {
    throw "A ZIP fájl nem található: $ZipPath"
}

New-Item -ItemType Directory -Force -Path $Target | Out-Null
New-Item -ItemType Directory -Force -Path $Temp | Out-Null

try {
    Expand-Archive -Path $ZipPath -DestinationPath $Temp -Force

    $Source = Join-Path $Temp "app\src\main\assets\photos"
    if (-not (Test-Path $Source)) {
        throw "A ZIP nem a várt offline fotócsomag struktúrát tartalmazza."
    }

    Get-ChildItem -Path $Target -File |
        Where-Object { $_.Extension -match '^\.(jpg|jpeg|png|webp)$' } |
        Remove-Item -Force

    Copy-Item -Path (Join-Path $Source "*") -Destination $Target -Force

    $Count = (
        Get-ChildItem -Path $Target -File |
        Where-Object { $_.Extension -match '^\.(jpg|jpeg|png|webp)$' }
    ).Count

    Write-Host ""
    Write-Host "Kész: $Count offline fotó bekerült ide:"
    Write-Host $Target
    Write-Host ""
    Write-Host "Ezután Android Studio: Gradle Sync -> Run"
}
finally {
    if (Test-Path $Temp) {
        Remove-Item -Recurse -Force $Temp
    }
}
