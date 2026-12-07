$ErrorActionPreference = 'Stop'
$root = 'C:\Users\Beeghley\Desktop\etched'
$stage = "$root\.mcref\stage"
if (Test-Path $stage) { Remove-Item -Recurse -Force $stage }
New-Item -ItemType Directory -Force $stage | Out-Null
Copy-Item -Recurse -Force "$root\.mcref\full\*" $stage
Copy-Item -Recurse -Force "$root\src\main\resources\*" $stage
Copy-Item -Recurse -Force "$root\src\generated\resources\*" $stage
# jlayer classes (shaded, no nested jar)
$tmp = "$root\.mcref\jlayer-extract"
if (Test-Path $tmp) { Remove-Item -Recurse -Force $tmp }
New-Item -ItemType Directory -Force $tmp | Out-Null
Push-Location $tmp
& 'C:\Users\Beeghley\.jdks\jdk-25.0.5.1+2\bin\jar.exe' xf "$root\.mcref\libs\extra\jlayer.jar"
Pop-Location
Copy-Item -Recurse -Force "$tmp\javazoom" $stage
# expand fabric.mod.json placeholders
$fmj = Get-Content "$stage\fabric.mod.json" -Raw
$fmj = $fmj.Replace('${version}', '5.1.0').Replace('${mod_id}', 'etched').Replace('${mod_name}', 'Etched').Replace('${mod_description}', 'A new form of entertainment.').Replace('${mod_authors}', 'Ocelot, Jackson, Farcr (Art), AstraZoey (Sound Design)').Replace('${mod_license}', 'GPLv3')
[System.IO.File]::WriteAllText("$stage\fabric.mod.json", $fmj)
New-Item -ItemType Directory -Force "$root\build\libs" | Out-Null
$jar = "$root\build\libs\etched-5.1.0.jar"
if (Test-Path $jar) { Remove-Item -Force $jar }
& 'C:\Users\Beeghley\.jdks\jdk-25.0.5.1+2\bin\jar.exe' --create --file $jar -C $stage .
"jar exit=$LASTEXITCODE"
if (Test-Path $jar) { (Get-Item $jar).Length }