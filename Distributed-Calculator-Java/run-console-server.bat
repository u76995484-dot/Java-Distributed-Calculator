@echo off
cd /d "%~dp0"
if not exist out/calculator/server/ConsoleServerMain.class call build.bat
if errorlevel 1 exit /b 1
java -cp out calculator.server.ConsoleServerMain %*
