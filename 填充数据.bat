@echo off
setlocal
cd /d "%~dp0"
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0deploy\oa-manager.ps1" -Action SeedDemo
set "RC=%ERRORLEVEL%"
echo.
pause
exit /b %RC%
