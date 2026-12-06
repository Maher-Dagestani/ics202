@echo off
setlocal

cd /d "%~dp0"

echo Compiling...
if exist out rmdir /s /q out
mkdir out

dir /s /b src\*.java > sources.txt
javac -cp "lib\*" -d out @sources.txt
set COMPILE_RESULT=%ERRORLEVEL%
del sources.txt

if not "%COMPILE_RESULT%"=="0" (
    echo.
    echo Compilation failed. Fix the errors above and try again.
    pause
    exit /b 1
)

echo Starting...
java -Djline.terminal=jansi -cp "out;lib\*" Main

echo.
pause
endlocal