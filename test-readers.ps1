param([string]$Archive='Gnomes.dat', [string]$Jdk, [switch]$ComparePillow)
$ErrorActionPreference='Stop'
if(!$Jdk){$Jdk=Get-ChildItem 'C:\Program Files\Eclipse Adoptium\jdk-8*' -Directory -ErrorAction SilentlyContinue | Sort-Object Name | Select-Object -Last 1 -ExpandProperty FullName}
if(!$Jdk -and $env:JAVA_HOME){$Jdk=$env:JAVA_HOME}
if(!$Jdk -or !(Test-Path "$Jdk\bin\javac.exe")){throw 'JDK 8 not found: pass -Jdk with its folder'}
Set-Location $PSScriptRoot
New-Item -ItemType Directory -Force build\reader-tests,analysis | Out-Null
& "$Jdk\bin\javac.exe" -encoding UTF-8 -d build\reader-tests android\src\org\braveopendwarves\data\*.java tests\ReaderTest.java tests\CombatTest.java tests\RunStateTest.java tests\MigrationTest.java tests\AllocTest.java tests\SmoothTest.java tests\KeyControlsTest.java tests\GameRulesTest.java tests\TextsTest.java tests\Bd2RoomTest.java tests\Bd2DataTest.java tests\Bd2WorldTest.java tests\Bd2ShopTest.java tests\TreasuresDataTest.java tests\TreasuresSessionTest.java tests\Mo3Test.java tests\device\org\braveopendwarves\GameRuleChecks.java tests\AnimationTest.java tests\LiftTest.java tests\SoundTest.java tests\MusicTest.java tests\ParticlesTest.java tests\HudTest.java tests\MenuTest.java tests\DoorTest.java tests\ItemTest.java tests\TimeStopTest.java tests\NativePasswordTest.java tests\EnvironmentTest.java tests\HeroFramesTest.java tests\BossTest.java tests\BossVictoryTest.java tests\ProjectileTest.java tests\SessionTest.java tests\RetryTest.java tests\ScoreLifeTest.java tests\PasswordStartTest.java tests\HiscoreTest.java tests\DeveloperCodeTest.java tests\BlinkTilesTest.java tests\FuzzTest.java tests\ReachReport.java
if($LASTEXITCODE -ne 0){throw 'Reader compilation failed'}
& "$Jdk\bin\java.exe" -cp build\reader-tests ReaderTest $Archive | Out-File analysis\reader-tests.txt -Encoding utf8
if($LASTEXITCODE -ne 0){throw 'Reader tests failed'}
Get-Content analysis\reader-tests.txt -Tail 1
& "$Jdk\bin\java.exe" -cp build\reader-tests CombatTest
if($LASTEXITCODE -ne 0){throw 'Combat tests failed'}
& "$Jdk\bin\java.exe" -cp build\reader-tests RunStateTest
if($LASTEXITCODE -ne 0){throw 'Checkpoint tests failed'}
& "$Jdk\bin\java.exe" -cp build\reader-tests MigrationTest $Archive
if($LASTEXITCODE -ne 0){throw 'Migration tests failed'}
& "$Jdk\bin\java.exe" -cp build\reader-tests AllocTest $Archive
if($LASTEXITCODE -ne 0){throw 'Allocation test failed'}
& "$Jdk\bin\java.exe" -cp build\reader-tests SmoothTest $Archive
if($LASTEXITCODE -ne 0){throw 'Smooth drawing test failed'}
& "$Jdk\bin\java.exe" -cp build\reader-tests KeyControlsTest
if($LASTEXITCODE -ne 0){throw 'Key control test failed'}
& "$Jdk\bin\java.exe" -cp build\reader-tests org.braveopendwarves.GameRulesTest $Archive
if($LASTEXITCODE -ne 0){throw 'Game rule checks failed'}
& "$Jdk\bin\java.exe" -cp build\reader-tests TextsTest $Archive
if($LASTEXITCODE -ne 0){throw 'Text tests failed'}
foreach($v in 'gold','pl'){
    & "$Jdk\bin\java.exe" -cp build\reader-tests Bd2RoomTest "analysis\local-assets\bd2\$v\out\BD2.dat"
    if($LASTEXITCODE -ne 0){throw 'Brave Dwarves 2 screens failed'}
}
& "$Jdk\bin\java.exe" -cp build\reader-tests Bd2DataTest 'analysis\local-assets\bd2\gold\out\BD2.dat' 'analysis\local-assets\bd2\pl\out\BD2.dat'
if($LASTEXITCODE -ne 0){throw 'Brave Dwarves 2 data failed'}
& "$Jdk\bin\java.exe" -cp build\reader-tests Bd2WorldTest 'analysis\local-assets\bd2\gold\out\BD2.dat' 'analysis\local-assets\bd2\pl\out\BD2.dat'
if($LASTEXITCODE -ne 0){throw 'Brave Dwarves 2 data failed'}
& "$Jdk\bin\java.exe" -cp build\reader-tests Bd2ShopTest 'analysis\local-assets\bd2\gold\out\BD2.dat' 'analysis\local-assets\bd2\pl\out\BD2.dat'
if($LASTEXITCODE -ne 0){throw 'Brave Dwarves 2 data failed'}
& "$Jdk\bin\java.exe" -cp build\reader-tests TreasuresDataTest 'analysis\local-assets\bd2\treasures\Brave Dwarves Back For Treasures\Gnomes.dat'
if($LASTEXITCODE -ne 0){throw 'Back for Treasures data failed'}
& "$Jdk\bin\java.exe" -cp build\reader-tests TreasuresSessionTest 'analysis\local-assets\bd2\treasures\Brave Dwarves Back For Treasures\Gnomes.dat'
if($LASTEXITCODE -ne 0){throw 'Back for Treasures session failed'}
& "$Jdk\bin\java.exe" -cp build\reader-tests Mo3Test 'analysis\local-assets\bd2' $Archive
if($LASTEXITCODE -ne 0){throw 'MO3 music failed'}
& "$Jdk\bin\java.exe" -cp build\reader-tests AnimationTest
if($LASTEXITCODE -ne 0){throw 'Animation tests failed'}
& "$Jdk\bin\java.exe" -cp build\reader-tests LiftTest
if($LASTEXITCODE -ne 0){throw 'Lift tests failed'}
& "$Jdk\bin\java.exe" -cp build\reader-tests DoorTest
if($LASTEXITCODE -ne 0){throw 'Door tests failed'}
& "$Jdk\bin\java.exe" -cp build\reader-tests ItemTest
if($LASTEXITCODE -ne 0){throw 'Item tests failed'}
& "$Jdk\bin\java.exe" -cp build\reader-tests TimeStopTest $Archive
if($LASTEXITCODE -ne 0){throw 'Time stop tests failed'}
& "$Jdk\bin\java.exe" -cp build\reader-tests NativePasswordTest
if($LASTEXITCODE -ne 0){throw 'Native password tests failed'}
& "$Jdk\bin\java.exe" -cp build\reader-tests EnvironmentTest
if($LASTEXITCODE -ne 0){throw 'Environment tests failed'}
& "$Jdk\bin\java.exe" -cp build\reader-tests HeroFramesTest $Archive
if($LASTEXITCODE -ne 0){throw 'Hero frame tests failed'}
& "$Jdk\bin\java.exe" -cp build\reader-tests BossTest
if($LASTEXITCODE -ne 0){throw 'Boss tests failed'}
& "$Jdk\bin\java.exe" -cp build\reader-tests BossVictoryTest $Archive
if($LASTEXITCODE -ne 0){throw 'Boss victory tests failed'}
& "$Jdk\bin\java.exe" -cp build\reader-tests ProjectileTest
if($LASTEXITCODE -ne 0){throw 'Projectile tests failed'}
& "$Jdk\bin\java.exe" -cp build\reader-tests SessionTest $Archive
if($LASTEXITCODE -ne 0){throw 'Session tests failed'}
& "$Jdk\bin\java.exe" -cp build\reader-tests RetryTest $Archive
if($LASTEXITCODE -ne 0){throw 'Retry tests failed'}
& "$Jdk\bin\java.exe" -cp build\reader-tests ScoreLifeTest $Archive
if($LASTEXITCODE -ne 0){throw 'Score life tests failed'}
& "$Jdk\bin\java.exe" -cp build\reader-tests PasswordStartTest $Archive
if($LASTEXITCODE -ne 0){throw 'Password start tests failed'}
& "$Jdk\bin\java.exe" -cp build\reader-tests HiscoreTest
if($LASTEXITCODE -ne 0){throw 'Hiscore tests failed'}
& "$Jdk\bin\java.exe" -cp build\reader-tests DeveloperCodeTest $Archive
if($LASTEXITCODE -ne 0){throw 'Developer code tests failed'}
& "$Jdk\bin\java.exe" -cp build\reader-tests BlinkTilesTest
if($LASTEXITCODE -ne 0){throw 'Blink tile tests failed'}
& "$Jdk\bin\java.exe" -cp build\reader-tests SoundTest $Archive
if($LASTEXITCODE -ne 0){throw 'Sound tests failed'}
& "$Jdk\bin\java.exe" -cp build\reader-tests MusicTest $Archive
if($LASTEXITCODE -ne 0){throw 'Music tests failed'}
& "$Jdk\bin\java.exe" -cp build\reader-tests org.braveopendwarves.data.ParticlesTest $Archive
if($LASTEXITCODE -ne 0){throw 'Particle tests failed'}
& "$Jdk\bin\java.exe" -cp build\reader-tests HudTest $Archive
if($LASTEXITCODE -ne 0){throw 'HUD tests failed'}
& "$Jdk\bin\java.exe" -cp build\reader-tests MenuTest $Archive
if($LASTEXITCODE -ne 0){throw 'Menu tests failed'}
& "$Jdk\bin\java.exe" -cp build\reader-tests FuzzTest $Archive
if($LASTEXITCODE -ne 0){throw 'Fuzz tests failed'}
if($ComparePillow){
    python tests\compare_pcx.py $Archive analysis\reader-tests.txt
    if($LASTEXITCODE -ne 0){throw 'Pillow comparison failed'}
}





