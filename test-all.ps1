param([string]$Archive='Gnomes.dat', [string]$Jdk)
$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
if(!$Jdk){
    $Jdk=@(Get-ChildItem 'C:\Program Files\Eclipse Adoptium' -Directory -Filter 'jdk-8*' -ErrorAction SilentlyContinue | Select-Object -First 1 -ExpandProperty FullName)
    if(!$Jdk){$Jdk='C:\Program Files\Android\Android Studio\jbr'}
}
& "$PSScriptRoot\test-readers.ps1" -Archive $Archive -Jdk $Jdk
python -I "$PSScriptRoot\tools\decomp_map.py"
if($LASTEXITCODE -ne 0){ throw 'decomp_map self-test failed' }
python -I "$PSScriptRoot\tools\decomp_subsystems.py"
if($LASTEXITCODE -ne 0){ throw 'decomp_subsystems self-test failed' }
python -I "$PSScriptRoot\tools\port_coverage.py"
if($LASTEXITCODE -ne 0){ throw 'port_coverage self-test failed' }
Write-Host 'ALL DESKTOP TESTS PASSED'
