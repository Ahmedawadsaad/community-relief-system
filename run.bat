@echo off
setlocal

cd /d "%~dp0"

echo ================================
echo Community Relief System
echo Compiling Java files...
echo ================================

if not exist out mkdir out

if exist sources.txt del sources.txt

for /r src %%f in (*.java) do echo "%%f" >> sources.txt

javac -cp "lib/*" -d out @sources.txt

if errorlevel 1 (
    echo.
    echo Compilation failed!
    pause
    exit /b 1
)

echo.
echo Compilation successful!

java -cp "out;lib/*" relief.App

if errorlevel 1 pause

endlocal