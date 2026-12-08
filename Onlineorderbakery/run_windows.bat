@echo off
cd /d "%~dp0"
echo Compiling Online Bakery ...
if exist out rmdir /s /q out
mkdir out
javac -encoding UTF-8 -d out src\*.java
if errorlevel 1 (
  echo.
  echo Compile failed. Please install the JDK (Java 8 or newer) and try again.
  pause
  exit /b 1
)
echo Starting Online Bakery ...
java -cp out Main
