@echo off
cd /d "%~dp0"
call build.bat
if errorlevel 1 exit /b 1
echo Compiling test class...
javac -encoding UTF-8 -cp out -d out tests/CalculatorEngineTest.java
if errorlevel 1 exit /b 1
echo Running tests...
java -cp out CalculatorEngineTest
pause
