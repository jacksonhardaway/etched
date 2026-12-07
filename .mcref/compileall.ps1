$ErrorActionPreference = 'Continue'
$root = 'C:\Users\Beeghley\Desktop\etched'
$lib = "$root\.mcref\libs"
$out = "$root\.mcref\full"
if (Test-Path $out) { Remove-Item -Recurse -Force $out }
New-Item -ItemType Directory -Force $out | Out-Null
$cp = "$lib\minecraft-aw.jar;$lib\mixin.jar;$lib\loader.jar;$lib\extra\*;$lib\fabric-api\*"
$files = Get-ChildItem -Recurse -Filter *.java "$root\src\main\java" | ForEach-Object { $_.FullName }
$listFile = "$root\.mcref\sources.txt"
[System.IO.File]::WriteAllLines($listFile, $files)
$log = "$root\.mcref\javac.log"
$lines = & 'C:\Users\Beeghley\.jdks\jdk-25.0.5.1+2\bin\javac.exe' -nowarn -proc:none --release 25 -encoding UTF-8 -Xmaxerrs 20000 -cp $cp -d $out ('@' + $listFile) 2>&1 | ForEach-Object { $_.ToString() }
[System.IO.File]::WriteAllLines($log, $lines)
"EXIT=$LASTEXITCODE files=$($files.Count) loglines=$($lines.Count)"