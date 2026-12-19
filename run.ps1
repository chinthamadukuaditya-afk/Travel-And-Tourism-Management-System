# Travel & Tourism Management System - PowerShell Launcher
$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $scriptDir

Write-Host "========================================================" -ForegroundColor Cyan
Write-Host "  Travel & Tourism Management System - Desktop Launcher" -ForegroundColor Cyan
Write-Host "========================================================" -ForegroundColor Cyan
Write-Host ""

if (-not (Test-Path "$scriptDir\target\classes\com\travel\tourism\TravelApp.class")) {
    Write-Host "Compiling Java classes..." -ForegroundColor Yellow
    cmd /c "$scriptDir\build.bat"
}

Write-Host "Starting Travel & Tourism Management System..." -ForegroundColor Green
java -cp "$scriptDir\target\classes;$scriptDir\lib\*;$scriptDir\src\main\resources" com.travel.tourism.TravelApp $args
