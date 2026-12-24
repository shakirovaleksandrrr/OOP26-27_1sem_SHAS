$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
$jdk = $env:JAVA_HOME
if (!$jdk) { $jdk = 'C:\Program Files\Java\jdk-21' }
$env:Path = "$jdk\bin;$env:Path"
$main = 'ru.fa.finance.cli/ru.fa.finance.cli.Main'
foreach ($name in 'core','reflect','cli') {
    $files = (Get-ChildItem "finance-$name/src/main/java" -Recurse -Filter *.java).FullName
    javac -encoding UTF-8 --module-path out/mods -d "out/mods/ru.fa.finance.$name" $files
    if ($LASTEXITCODE) { exit 1 }
}
java "-Dstdout.encoding=UTF-8" --module-path out/mods -m $main
if ($LASTEXITCODE) { exit 1 }

# Пробуем обратиться к внутреннему пакету из cli.
'import ru.fa.finance.internal.InternalCalculator; class Probe {}' | Set-Content out/Probe.java -Encoding ascii
$ErrorActionPreference = 'Continue'
javac '-J-Duser.language=en' --module-path out/mods --patch-module ru.fa.finance.cli=out --add-modules ru.fa.finance.cli -d out/probe out/Probe.java 2> out/access.txt
if (!$LASTEXITCODE -or !(Select-String 'does not export|not visible' out/access.txt)) { throw 'Check out/access.txt' }
$ErrorActionPreference = 'Stop'
Write-Host 'Expected compiler diagnostic:'
Select-String 'is not visible|does not export' out/access.txt | ForEach-Object { Write-Host $_.Line }

# Открываем поле только для модуля reflect на время запуска.
java "-Dstdout.encoding=UTF-8" --module-path out/mods --add-opens ru.fa.finance.core/ru.fa.finance.model=ru.fa.finance.reflect -m $main
if ($LASTEXITCODE) { exit 1 }
javac -d out/legacy legacy/Legacy.java
if ($LASTEXITCODE) { exit 1 }
jar --create --file out/legacy-utils.jar -C out/legacy .
if ($LASTEXITCODE) { exit 1 }
jar --describe-module --file out/legacy-utils.jar
if ($LASTEXITCODE) { exit 1 }
if (Test-Path out/image) { Remove-Item -LiteralPath "$PSScriptRoot\out\image" -Recurse -Force }
jlink --module-path "$jdk\jmods;out/mods" --add-modules ru.fa.finance.cli --output out/image
if ($LASTEXITCODE) { exit 1 }
(Get-ChildItem out/image -Recurse -File | Measure-Object Length -Sum).Sum
& .\out\image\bin\java.exe "-Dstdout.encoding=UTF-8" -m $main
exit $LASTEXITCODE


