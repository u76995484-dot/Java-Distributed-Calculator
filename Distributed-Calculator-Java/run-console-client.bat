@echo off
cd /d "%~dp0"
if not exist out/calculator/client/ConsoleClientMain.class call build.bat
if errorlevel 1 exit /b 1
java -cp out calculator.client.ConsoleClientMain %*
