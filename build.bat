@echo off
cd /d "%~dp0"
where gradle >nul 2>nul || (echo Gradle is not installed. See README.md & pause & exit /b 1)
call gradle build
echo.
echo If it says BUILD SUCCESSFUL, your mod is in build\libs
pause
