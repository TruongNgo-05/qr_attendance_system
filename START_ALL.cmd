@echo off
setlocal
cd /d "%~dp0"
if not exist "backend\src\main\resources\application-local.yml" (
  powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0setup-local.ps1"
  if errorlevel 1 (pause & exit /b 1)
)
start "Coffee Backend" cmd /c ""%~dp002_START_BACKEND.cmd""
start "Coffee Frontend" cmd /c ""%~dp003_START_FRONTEND.cmd""
