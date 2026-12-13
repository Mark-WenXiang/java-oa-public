@echo off
setlocal
cd /d "%~dp0.."
set "BASE=%CD%"
set "CLS=%BASE%\java-oa\web\WEB-INF\classes"
set "JDBCEX=%BASE%\java-oa\jdbc.properties.example"
set "REDISEX=%BASE%\java-oa\src\redis.properties.example"
if not exist "%BASE%\java-oa\web" (
  set "CLS=%BASE%\web\WEB-INF\classes"
  set "JDBCEX=%BASE%\jdbc.properties.example"
  set "REDISEX=%BASE%\src\redis.properties.example"
)

echo ============================================
echo   OA System - Generate Local Config
echo ============================================
if not exist "%CLS%" mkdir "%CLS%"
copy /y "%JDBCEX%" "%CLS%\jdbc.properties" >nul
copy /y "%REDISEX%" "%CLS%\redis.properties" >nul

set /p DBU=Database username [default oa]:
if "%DBU%"=="" set "DBU=oa"
set /p DBP=Database password [default oa123456]:
if "%DBP%"=="" set "DBP=oa123456"
set /p RP=Redis password [empty = no password]:

powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0fill-config.ps1" -Base "%BASE%" -DbUser "%DBU%" -DbPass "%DBP%" -RedisPass "%RP%"
if errorlevel 1 ( echo [ERROR] Failed to write config & pause & exit /b 1 )

echo.
echo Config written:
echo   %CLS%\jdbc.properties
echo   %CLS%\redis.properties
echo To change values later, edit these two files with Notepad.
pause
