@echo off
cd /d "%~dp0"
call build.bat
if errorlevel 1 exit /b 1
echo Starting Distributed Calculator Server GUI...
java -cp out calculator.server.ServerApp
