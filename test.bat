@echo off
setlocal
cd /d "%~dp0"
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0deploy\test.ps1" %*
set "RC=%ERRORLEVEL%"
echo.
pause
exit /b %RC%
