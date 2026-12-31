$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$android = "$env:LOCALAPPDATA\Android\Sdk\platforms\android-35\android.jar"
$out = Join-Path $root ("build\remote-" + [guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $out | Out-Null
# Run the production service and preferences code on the JVM. Use SDK key constants
# and a small in-memory Android facade. No TV, ADB or live remote is required.
foreach ($name in 'Buttons','VoiceService') {
    $source = Get-Content -LiteralPath "$root\src\$name.java" -Raw -Encoding UTF8
    $source = $source -replace '(?m)^import android\..*;$',''
    $source = $source.Replace('KeyEvent.KEYCODE_', 'android.view.KeyEvent.KEYCODE_')
    $source | Set-Content -LiteralPath "$out\$name.java" -Encoding utf8NoBOM
}
javac --release 8 -encoding UTF-8 -Xlint:-options -classpath $android -d $out "$out\Buttons.java" "$out\VoiceService.java" "$root\src\Protocol.java" "$PSScriptRoot\RemoteTest.java"
if ($LASTEXITCODE) { throw 'Remote test compilation failed' }
java -cp "$out;$android" vn.cuong.doiloa.RemoteTest
if ($LASTEXITCODE) { throw 'Remote tests failed' }
