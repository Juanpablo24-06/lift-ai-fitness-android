[CmdletBinding()]
param(
    [Parameter(Mandatory = $true)]
    [ValidateSet('Prepare', 'Publish')]
    [string]$Mode,
    [string]$NotesFile,
    [string]$ManifestPath = 'tmp/github-debug-publication.json',
    [switch]$AllowLegacySignatureChange
)

$ErrorActionPreference = 'Stop'
$repo = 'Juanpablo24-06/lift-ai-fitness-android'
$expectedCertificate = '9D451F590BEF60F7A94FE9ADDD88F4C7415EB7B97D36D2C3A53F0210DFA7895D'
$root = Split-Path $PSScriptRoot -Parent
Set-Location -LiteralPath $root
$ManifestPath = [IO.Path]::GetFullPath((Join-Path $root $ManifestPath))
$utf8 = New-Object System.Text.UTF8Encoding($false)

function Assert-Exit([string]$Action) {
    if ($LASTEXITCODE -ne 0) { throw "$Action (exit $LASTEXITCODE)." }
}

function Read-Version {
    $values = @{}
    foreach ($line in Get-Content -LiteralPath 'version.properties') {
        if ($line -match '^([^=]+)=(.*)$') { $values[$Matches[1]] = $Matches[2].Trim() }
    }
    if ($values.VERSION_CODE -notmatch '^\d+$' -or !$values.VERSION_NAME) {
        throw 'version.properties no contiene una version valida.'
    }
    return $values
}

function Confirm-Apk([string]$ApkPath) {
    $certificate = (& $script:java '-jar' $script:signer 'verify' '--print-certs' $ApkPath 2>$null) -join "`n"
    Assert-Exit 'No se pudo verificar la firma del APK'
    if ($certificate -notmatch 'Signer #1 certificate SHA-256 digest: ([0-9a-fA-F]+)') {
        throw 'No se encontro el certificado del APK.'
    }
    if ($Matches[1].ToUpperInvariant() -ne $expectedCertificate) {
        throw 'El APK no usa la firma estable esperada. No se publicara.'
    }
    return (Get-FileHash -LiteralPath $ApkPath -Algorithm SHA256).Hash
}

Get-Command gh -ErrorAction Stop | Out-Null
if (!$env:JAVA_HOME) { throw 'Configura JAVA_HOME antes de publicar.' }
$script:java = Join-Path $env:JAVA_HOME 'bin/java.exe'
if (!(Test-Path -LiteralPath $script:java)) { throw 'JAVA_HOME no contiene Java para Windows.' }
$sdk = $env:ANDROID_HOME
if (!$sdk -and $env:LOCALAPPDATA) { $sdk = Join-Path $env:LOCALAPPDATA 'Android/Sdk' }
$signers = @(Get-ChildItem -LiteralPath (Join-Path $sdk 'build-tools') -Filter 'apksigner.jar' -Recurse |
    Sort-Object FullName)
if (!$signers.Count) { throw 'No se encontro apksigner.jar en Android SDK.' }
$script:signer = $signers[-1].FullName
& gh auth status *> $null
Assert-Exit 'GitHub CLI no esta autenticada'
$visibility = (& gh api "repos/$repo" --jq '.visibility') -join ''
Assert-Exit 'No se pudo consultar el repositorio de distribucion'
if ($visibility -ne 'public') { throw 'El repositorio de distribucion debe ser publico.' }

$lockPath = Join-Path ([IO.Path]::GetTempPath()) 'lift-github-debug-publish.lock'
New-Item -ItemType Directory -Path $lockPath -ErrorAction Stop | Out-Null
try {
    $version = Read-Version
    if ($Mode -eq 'Prepare') {
        $homeFolder = [Environment]::GetFolderPath('UserProfile')
        foreach ($file in @('lift-release.jks', 'release-store.pass')) {
            if (!(Test-Path -LiteralPath (Join-Path $homeFolder ".config/lift/$file"))) {
                throw 'Falta la firma estable local. No se publicara.'
            }
        }
        $tags = @(& gh api --paginate "repos/$repo/releases" --jq '.[].tag_name')
        Assert-Exit 'No se pudieron consultar las releases existentes'
        $highest = 0
        foreach ($tag in $tags) {
            if ($tag -match '^v.+-debug-(\d+)$') { $highest = [Math]::Max($highest, [int]$Matches[1]) }
        }
        $code = [Math]::Max([int]$version.VERSION_CODE, $highest) + 1
        $text = [IO.File]::ReadAllText((Join-Path $root 'version.properties'))
        $text = [regex]::Replace($text, '(?m)^VERSION_CODE=\d+', "VERSION_CODE=$code")
        [IO.File]::WriteAllText((Join-Path $root 'version.properties'), $text, $utf8)
        & (Join-Path $root 'gradlew.bat') ':app:testDebugUnitTest' ':app:lintDebug' ':app:assembleDebug' '-Plift.requireStableSigning=true' '--no-daemon' '--max-workers=1' '-Dorg.gradle.jvmargs=-Xmx1536m -XX:MaxMetaspaceSize=768m -XX:TieredStopAtLevel=1 -Dfile.encoding=UTF-8' '--console=plain'
        Assert-Exit 'Fallaron las pruebas, lint o compilacion debug'
        $apk = Join-Path $root 'app/build/outputs/apk/debug/app-debug.apk'
        $hash = Confirm-Apk $apk
        $metadataPath = Join-Path $root 'app/build/outputs/apk/debug/output-metadata.json'
        $metadata = Get-Content -LiteralPath $metadataPath -Raw | ConvertFrom-Json
        if ($metadata.applicationId -ne 'com.juan.lift' -or $metadata.variantName -ne 'debug' -or
            $metadata.elements[0].versionCode -ne $code) {
            throw 'El APK no corresponde al paquete, variante y version preparados.'
        }
        $manifest = [ordered]@{
            repository = $repo; versionName = $version.VERSION_NAME; versionCode = $code
            tag = "v$($version.VERSION_NAME)-debug-$code"
            apk = $apk; sha256 = $hash; certificateSha256 = $expectedCertificate
            assetName = "lift-debug-v$($version.VERSION_NAME)-$code.apk"
        }
        New-Item -ItemType Directory -Force -Path (Split-Path $ManifestPath) | Out-Null
        [IO.File]::WriteAllText($ManifestPath, ($manifest | ConvertTo-Json), $utf8)
        Write-Output "APK preparado y verificado: $ManifestPath"
    } else {
        if (!$NotesFile -or !(Test-Path -LiteralPath $NotesFile)) { throw 'Falta el archivo de notas de version.' }
        $manifest = Get-Content -LiteralPath $ManifestPath -Raw | ConvertFrom-Json
        if ($manifest.repository -ne $repo -or $manifest.versionCode -ne [int]$version.VERSION_CODE -or
            $manifest.versionName -ne $version.VERSION_NAME -or $manifest.certificateSha256 -ne $expectedCertificate) {
            throw 'El manifiesto no corresponde a la version actual.'
        }
        if ((Confirm-Apk $manifest.apk) -ne $manifest.sha256) { throw 'El APK cambio despues de prepararlo.' }
        $latest = (& gh api "repos/$repo/releases/latest") -join "`n" | ConvertFrom-Json
        Assert-Exit 'No se pudo consultar la firma de la release anterior'
        if ($latest.body -match '(?im)^SHA-256 del certificado(?: de firma)?:\s*([0-9a-fA-F:]{64,95})\s*$') {
            $previousCertificate = $Matches[1].Replace(':', '').ToUpperInvariant()
            if ($previousCertificate -ne $expectedCertificate -and !$AllowLegacySignatureChange) {
                throw 'La release anterior usa otra firma. Hace falta resolver la compatibilidad o autorizar -AllowLegacySignatureChange y avisar en las notas.'
            }
        }
        $encodedVersion = (& gh api "repos/$repo/contents/version.properties?ref=main" --jq '.content') -join ''
        Assert-Exit 'No se pudo leer la version del codigo publico'
        $remoteVersion = [Text.Encoding]::UTF8.GetString([Convert]::FromBase64String($encodedVersion))
        if ($remoteVersion -notmatch "(?m)^VERSION_CODE=$($manifest.versionCode)\r?$" -or
            $remoteVersion -notmatch "(?m)^VERSION_NAME=$([regex]::Escape($manifest.versionName))\r?$") {
            throw 'Primero publica el codigo con la version preparada en main.'
        }
        $target = (& gh api "repos/$repo/git/ref/heads/main" --jq '.object.sha') -join ''
        Assert-Exit 'No se pudo resolver el commit publico'
        $assetPath = Join-Path (Split-Path $ManifestPath) $manifest.assetName
        Copy-Item -LiteralPath $manifest.apk -Destination $assetPath
        & gh release create $manifest.tag $assetPath --repo $repo --target $target --latest --title "Lift $($manifest.versionName) debug ($($manifest.versionCode))" --notes-file $NotesFile
        Assert-Exit 'No se pudo publicar la release'
        & gh release view $manifest.tag --repo $repo --json url --jq '.url'
        Assert-Exit 'No se pudo verificar la release creada'
    }
} finally {
    Remove-Item -LiteralPath $lockPath -ErrorAction SilentlyContinue
}
