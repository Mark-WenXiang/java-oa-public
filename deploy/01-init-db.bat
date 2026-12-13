@echo off
setlocal
cd /d "%~dp0.."
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0oa-manager.ps1" -Action InitDb
set "RC=%ERRORLEVEL%"
echo.
pause
exit /b %RC%
