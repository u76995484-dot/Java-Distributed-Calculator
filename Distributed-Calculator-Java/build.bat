@echo off
setlocal EnableExtensions EnableDelayedExpansion
cd /d "%~dp0"
if not exist out mkdir out
echo [1/2] Compiling project sources...
rem javac argument files treat backslashes as escape characters, so use forward slashes.
> sources.txt (
  for /r src %%f in (*.java) do (
    set "source=%%f"
    set "source=!source:\=/!"
    echo "!source!"
  )
)
javac -encoding UTF-8 -d out @sources.txt
if errorlevel 1 (
  echo.
  echo BUILD FAILED. Please send the complete error message.
  del sources.txt >nul 2>&1
  pause
  exit /b 1
)
del sources.txt >nul 2>&1
echo [2/2] Build completed successfully.
echo Run run-server.bat to start the GUI server, or run-client.bat to start a GUI client.
endlocal
