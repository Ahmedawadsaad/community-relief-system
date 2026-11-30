@echo off
cd /d "%~dp0"
java -cp "lib/*" relief.App
if errorlevel 1 pause
