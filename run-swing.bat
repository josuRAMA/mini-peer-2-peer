@echo off
REM Mini-Xender Swing GUI Launcher (Windows)
REM Usage: run-swing.bat [deviceName] [storageDir] [tcpPort] [udpPort]

setlocal enabledelayedexpansion

set "DEVICE_NAME=%1"
set "STORAGE_DIR=%2"
set "TCP_PORT=%3"
set "UDP_PORT=%4"

if "!DEVICE_NAME!"=="" (
    for /f "tokens=*" %%i in ('hostname') do set "DEVICE_NAME=%%i"
)
if "!STORAGE_DIR!"=="" set "STORAGE_DIR=storage"
if "!TCP_PORT!"=="" set "TCP_PORT=9000"
if "!UDP_PORT!"=="" set "UDP_PORT=8888"

echo.
echo 🚀 Starting Mini-Xender Swing GUI...
echo    Device: !DEVICE_NAME!
echo    Storage: !STORAGE_DIR!
echo    TCP Port: !TCP_PORT!
echo    UDP Port: !UDP_PORT!
echo.

cd /d "%~dp0"

REM Compile the project
echo 🔧 Compiling project...
if exist out (
    rmdir /s /q out
)
mkdir out

REM Compile all Java files
setlocal
for /r "src/main/java" %%f in (*.java) do (
    set "JAVA_FILES=!JAVA_FILES! %%f"
)

javac -d out !JAVA_FILES!

REM Run Swing UI
echo ⏳ Starting application...
java -cp out p2p.main.SwingUI "!DEVICE_NAME!" "!STORAGE_DIR!" "!TCP_PORT!" "!UDP_PORT!"

pause
