@echo off
setlocal
cd /d "%~dp0"
if not exist "backend\src\main\resources\application-local.yml" (
  powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0setup-local.ps1"
  if errorlevel 1 (pause & exit /b 1)
)
cd backend
call mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=local
if errorlevel 1 echo Backend failed. Read the error above and README.md.
pause
