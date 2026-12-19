@echo off
setlocal
echo ========================================================
echo  Travel ^& Tourism Management System - Desktop Launcher
echo ========================================================
echo.

rem Navigate to script directory
cd /d "%~dp0"

rem Check if classes exist, if not compile them
if not exist "target\classes\com\travel\tourism\TravelApp.class" (
    echo Compiling application sources...
    call "%~dp0build.bat"
    if errorlevel 1 (
        echo Compilation failed. Please check errors above.
        pause
        exit /b 1
    )
)

echo Starting Travel ^& Tourism Management System...
echo.

rem Run application with all libraries and resources in classpath
java -cp "target/classes;lib/*;src/main/resources" com.travel.tourism.TravelApp %*

if errorlevel 1 (
    echo.
    echo Application exited with an error.
    pause
)
