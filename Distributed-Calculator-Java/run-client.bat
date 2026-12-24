@echo off
cd /d "%~dp0"
if not exist out/calculator/client/ClientApp.class call build.bat
if errorlevel 1 exit /b 1
echo Starting Distributed Calculator Client GUI...
java -cp out calculator.client.ClientApp
