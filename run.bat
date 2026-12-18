@echo off
setlocal EnableDelayedExpansion

cd /d "%~dp0"

echo ================================================
echo  Community Relief System  (prototype - fictional data)
echo ================================================

rem ---- Find a JDK: JAVA_HOME first, then the javac on PATH. ----
rem java.exe is always taken from the SAME JDK as javac, so an older
rem Java 8 runtime on PATH can no longer break the launch.
set "JDK_BIN="
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" set "JDK_BIN=%JAVA_HOME%\bin"
if not defined JDK_BIN (
    for %%i in (javac.exe) do set "JAVAC_PATH=%%~$PATH:i"
    if defined JAVAC_PATH for %%d in ("!JAVAC_PATH!") do set "JDK_BIN=%%~dpd"
)
if not defined JDK_BIN (
    echo No JDK found. Install JDK 11 or newer, or set JAVA_HOME.
    pause
    exit /b 1
)
if "%JDK_BIN:~-1%"=="\" set "JDK_BIN=%JDK_BIN:~0,-1%"
echo Using JDK: %JDK_BIN%

if exist out rmdir /s /q out
mkdir out
if exist sources.txt del sources.txt
for /r src %%f in (*.java) do (
    set "SRC=%%f"
    echo "!SRC:\=/!">> sources.txt
)

echo Compiling...
"%JDK_BIN%\javac.exe" -encoding UTF-8 --release 11 -cp "lib/*" -d out @sources.txt
if errorlevel 1 (
    echo.
    echo Compilation failed!
    pause
    exit /b 1
)

echo Compilation successful. Starting the application...
"%JDK_BIN%\java.exe" -cp "out;lib/*" relief.App %*

if errorlevel 1 pause
endlocal
