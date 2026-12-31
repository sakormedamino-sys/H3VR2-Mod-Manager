$ErrorActionPreference='Stop'
$jdk=Join-Path $env:JAVA_HOME 'bin'
$bt=Join-Path $env:ANDROID_HOME 'build-tools\35.0.0'
$api=Join-Path $env:ANDROID_HOME 'platforms\android-34\android.jar'
if ($env:SILKY_BT) { $bt=$env:SILKY_BT }
if ($env:SILKY_API) { $api=$env:SILKY_API }
if (!$env:SILKY_SIGN -or !$env:SILKY_KEYSTORE) { throw 'Set SILKY_SIGN and SILKY_KEYSTORE first.' }
$store=(Resolve-Path $env:SILKY_KEYSTORE).Path
$folder=Join-Path $PSScriptRoot ('build\release-'+[guid]::NewGuid().ToString('N'))
[void][IO.Directory]::CreateDirectory($folder)
Push-Location $folder
try {
[void][IO.Directory]::CreateDirectory((Join-Path $folder 'dex'))
[void][IO.Directory]::CreateDirectory((Join-Path (Get-Location) "apkclasses"))
function Invoke-BuildStep($exe,[string[]]$params) {
 & $exe @params
 if($LASTEXITCODE -ne 0){ throw "Failed $exe" }
}
Invoke-BuildStep "$bt\aapt2.exe" @('compile','--dir','../../app/res','-o','resources.zip')
Invoke-BuildStep "$bt\aapt2.exe" @('link','resources.zip','-o','base.apk','--manifest','../../app/AndroidManifest.xml','-I',$api)
Invoke-BuildStep "$jdk\javac.exe" (@('-encoding','UTF-8','-source','11','-target','11','-classpath',$api,'-d','apkclasses') + (Get-ChildItem ../../app/src -Recurse -Filter *.java).FullName)
Invoke-BuildStep "$jdk\jar.exe" @('cf','core.jar','-C','apkclasses','.')
Invoke-BuildStep "$jdk\java.exe" @('-cp',"$bt\lib\d8.jar",'com.android.tools.r8.D8','--lib',$api,'--min-api','32','--output','dex','core.jar')
Invoke-BuildStep "$jdk\jar.exe" @('uf','base.apk','-C','dex','classes.dex','-C','../../app','assets')
Invoke-BuildStep "$bt\zipalign.exe" @('-f','4','base.apk','aligned.apk')
Invoke-BuildStep "$jdk\java.exe" @('-jar',"$bt\lib\apksigner.jar",'sign','--ks',$store,'--ks-pass','env:SILKY_SIGN','--out','Silky-Manager-1.3-beta1.apk','aligned.apk')
Get-Item Silky-Manager-1.3-beta1.apk | Select-Object FullName,Length
Invoke-BuildStep "$jdk\java.exe" @('-jar',"$bt\lib\apksigner.jar",'verify','--verbose','Silky-Manager-1.3-beta1.apk')
} finally { Pop-Location }
