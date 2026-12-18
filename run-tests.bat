@echo off
setlocal EnableDelayedExpansion
cd /d "%~dp0"

set "JDK_BIN="
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" set "JDK_BIN=%JAVA_HOME%\bin"
if not defined JDK_BIN (
    for %%i in (javac.exe) do set "JAVAC_PATH=%%~$PATH:i"
    if defined JAVAC_PATH for %%d in ("!JAVAC_PATH!") do set "JDK_BIN=%%~dpd"
)
if not defined JDK_BIN (
    echo No JDK found. Install JDK 11 or newer, or set JAVA_HOME.
    exit /b 1
)
if "%JDK_BIN:~-1%"=="\" set "JDK_BIN=%JDK_BIN:~0,-1%"

if exist out rmdir /s /q out
mkdir out
if exist sources.txt del sources.txt
for /r src %%f in (*.java) do (
    set "SRC=%%f"
    echo "!SRC:\=/!">> sources.txt
)
for /r test %%f in (*.java) do (
    set "SRC=%%f"
    echo "!SRC:\=/!">> sources.txt
)
"%JDK_BIN%\javac.exe" -encoding UTF-8 --release 11 -cp "lib/*" -d out @sources.txt || exit /b 1

set FAILED=0
for %%c in (PatternScenarios FullSystemTest relief.donations.AidPackageBuilderTest relief.donations.DonationRepositoryTest relief.donations.DonationServiceTest relief.donations.PackagePreparationServiceTest relief.delivery.DeliveryDemo relief.notify.NotificationsDemo) do (
    echo.
    echo ===== %%c =====
    "%JDK_BIN%\java.exe" -cp "out;lib/*" %%c
    if errorlevel 1 set FAILED=1
)
if exist donation_test.db del donation_test.db
if exist notify-demo.db del notify-demo.db
echo.
if "%FAILED%"=="1" (echo SOME CHECKS FAILED) else (echo ALL CHECKS PASSED)
pause
