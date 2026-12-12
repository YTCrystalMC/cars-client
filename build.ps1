# Builds Cars Client without Gradle (aapt2 -> javac -> d8 -> zipalign -> apksigner).
# Usage:
#   $env:CARS_KS_PASS = '<keystore password>'
#   powershell -NoProfile -ExecutionPolicy Bypass -File build.ps1 -Sdk <android-sdk> -Jdk <jdk17> -Keystore <file.jks> -Alias <alias> -Shizuku <dir>
# Requirements: JDK 17, Android SDK (platform 34, build-tools 34.0.0),
#   Shizuku API 13.1.5 jars (Maven Central dev.rikka.shizuku: api, provider, aidl, shared) as <dir>\<name>\classes.jar
param(
    [Parameter(Mandatory = $true)][string]$Sdk,
    [Parameter(Mandatory = $true)][string]$Jdk,
    [Parameter(Mandatory = $true)][string]$Keystore,
    [Parameter(Mandatory = $true)][string]$Alias,
    [Parameter(Mandatory = $true)][string]$Shizuku,
    [string]$Version = '1.0', [int]$Code = 1, [string]$Out = "$PSScriptRoot\out"
)
$ErrorActionPreference = 'Stop'
$pw = $env:CARS_KS_PASS; if (-not $pw) { throw 'Set $env:CARS_KS_PASS first' }
$env:JAVA_HOME = $Jdk   # d8.bat / apksigner.bat use it
$bt = "$Sdk\build-tools\34.0.0"; $aj = "$Sdk\platforms\android-34\android.jar"
$sz = @('api', 'provider', 'aidl', 'shared') | ForEach-Object { "$Shizuku\$_\classes.jar" }
$src = $PSScriptRoot; $b = "$src\build"
Set-Location $src; [Environment]::CurrentDirectory = $src
if (Test-Path $b) { Remove-Item $b -Recurse -Force }
New-Item -ItemType Directory "$b\res", "$b\gen", "$b\classes", "$b\dex", $Out -Force | Out-Null

& "$bt\aapt2.exe" compile --dir res -o "$b\res\res.zip"; if ($LASTEXITCODE) { throw 'aapt2 compile' }
& "$bt\aapt2.exe" link -o "$b\base.apk" -I $aj --manifest AndroidManifest.xml --min-sdk-version 21 --target-sdk-version 35 `
    --version-code $Code --version-name $Version --java "$b\gen" "$b\res\res.zip"; if ($LASTEXITCODE) { throw 'aapt2 link' }
$java = @(Get-ChildItem -Recurse src, "$b\gen" -Filter *.java | ForEach-Object { $_.FullName })
& "$Jdk\bin\javac.exe" -encoding UTF-8 --release 8 -nowarn -cp ("$aj;" + ($sz -join ';')) -d "$b\classes" @java; if ($LASTEXITCODE) { throw 'javac' }
& "$Jdk\bin\jar.exe" cf "$b\classes.jar" -C "$b\classes" .
& "$bt\d8.bat" --release --min-api 21 --lib $aj --output "$b\dex" "$b\classes.jar" @sz; if ($LASTEXITCODE) { throw 'd8' }
Add-Type -AssemblyName System.IO.Compression.FileSystem
$z = [IO.Compression.ZipFile]::Open("$b\base.apk", 'Update')
[void][IO.Compression.ZipFileExtensions]::CreateEntryFromFile($z, "$b\dex\classes.dex", 'classes.dex'); $z.Dispose()
& "$bt\zipalign.exe" -f -p 4 "$b\base.apk" "$b\aligned.apk"; if ($LASTEXITCODE) { throw 'zipalign' }
$apk = "$Out\Cars_Client_$Version.apk"
& "$bt\apksigner.bat" sign --ks $Keystore --ks-key-alias $Alias --ks-pass "env:CARS_KS_PASS" --key-pass "env:CARS_KS_PASS" --out $apk "$b\aligned.apk"
if ($LASTEXITCODE) { throw 'apksigner' }
"{0}  SHA256 {1}" -f $apk, (Get-FileHash $apk).Hash
