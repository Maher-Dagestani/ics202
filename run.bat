@echo off
cd /d "%~dp0"

if exist out rmdir /s /q out
mkdir out

dir /s /b src\*.java > sources.txt
javac -cp "lib\*" -d out @sources.txt
if errorlevel 1 (
    echo Compilation failed.
    pause
    exit /b 1
)

java -cp "out;lib\*" Main
pause
