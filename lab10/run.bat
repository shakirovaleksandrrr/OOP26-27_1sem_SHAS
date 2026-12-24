@echo off
setlocal
cd /d "%~dp0"
chcp 65001 > nul
powershell -NoProfile -ExecutionPolicy Bypass -File build.ps1
if errorlevel 1 exit /b 1
java -jar target\lab10-1.0.jar %*
if not defined LAB_BATCH pause
