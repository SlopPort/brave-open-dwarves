# D-05, D-08: builds an APK signed with the owner's key. The key and its password never enter the repository.
param([string]$Keystore="$HOME\slopport-release.keystore",[string]$Alias='slopport',[string]$Jdk='C:\Program Files\Android\Android Studio\jbr',[string]$Sdk="$env:LOCALAPPDATA\Android\Sdk")
$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
function Read-Password([string]$Text){
    $secure=Read-Host $Text -AsSecureString
    $p=[Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
    try{[Runtime.InteropServices.Marshal]::PtrToStringBSTR($p)}finally{[Runtime.InteropServices.Marshal]::ZeroFreeBSTR($p)}
}
$full=[IO.Path]::GetFullPath($Keystore)
if($full.StartsWith($PSScriptRoot+'\',[StringComparison]::OrdinalIgnoreCase)){throw 'Klucz musi lezec poza folderem projektu'}
$given=[bool]$env:BOD_KEYSTORE_PASSWORD
try{
    $new=!(Test-Path $full)
    if(!$given){
        if($new){Write-Host "Tworze nowy klucz: $full"}
        $env:BOD_KEYSTORE_PASSWORD=Read-Password 'Haslo klucza (min. 6 znakow)'
        if($new -and (Read-Password 'Powtorz haslo') -cne $env:BOD_KEYSTORE_PASSWORD){throw 'Hasla sie roznia, klucz nie powstal'}
    }
    if($env:BOD_KEYSTORE_PASSWORD.Length -lt 6){throw 'Haslo musi miec co najmniej 6 znakow'}
    if($new){
        & "$Jdk\bin\keytool.exe" -genkeypair -keystore $full -storetype PKCS12 -storepass:env BOD_KEYSTORE_PASSWORD -alias $Alias -dname 'CN=SlopPort' -keyalg RSA -keysize 4096 -validity 10000
        if($LASTEXITCODE -ne 0){throw 'Nie udalo sie utworzyc klucza'}
    }
    $env:BOD_KEYSTORE=$full;$env:BOD_KEY_ALIAS=$Alias
    $version=[regex]::Match((Get-Content android\AndroidManifest.xml -Raw),'versionName="([^"]+)"').Groups[1].Value
    $name="Brave-Open-Dwarves-$version-release"
    & .\build.ps1 -Sdk $Sdk -Jdk $Jdk -Version "$version-release"
    $signer=(& "$Sdk\build-tools\35.0.0\apksigner.bat" verify --print-certs "dist\$name.apk") -join "`n"
    if($LASTEXITCODE -ne 0 -or $signer -notmatch 'CN=SlopPort'){throw 'APK nie ma podpisu wydania'}
    $hash=(Get-FileHash "dist\$name.apk" -Algorithm SHA256).Hash.ToLower()
    [IO.File]::WriteAllText("$PSScriptRoot\dist\$name.apk.sha256","$hash  $name.apk`n")
    Write-Host "GOTOWE: dist\$name.apk"
    if($new){Write-Host "Zrob teraz kopie pliku $full i zapisz haslo w menedzerze hasel."}
}finally{
    if(!$given){Remove-Item Env:BOD_KEYSTORE_PASSWORD -ErrorAction SilentlyContinue}
    Remove-Item Env:BOD_KEYSTORE,Env:BOD_KEY_ALIAS -ErrorAction SilentlyContinue
}
