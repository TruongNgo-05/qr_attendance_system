@echo off
setlocal
cd /d "%~dp0"
where npm.cmd >nul 2>nul
if errorlevel 1 (
  echo Install Node.js 22 LTS and open this script again.
  pause
  exit /b 1
)
cd frontend
if not exist node_modules (
  call npm.cmd ci --no-audit --no-fund
  if errorlevel 1 (pause & exit /b 1)
)
call npm.cmd run dev -- --open
pause
