@echo off
cd /d "%~dp0"
echo Compiling Online Bakery (single file) ...
if exist out rmdir /s /q out
mkdir out
javac -encoding UTF-8 -d out OnlineBakeryComplete.java
if errorlevel 1 (
  echo.
  echo Compile failed. Please install the JDK (Java 8 or newer) and try again.
  pause
  exit /b 1
)
echo Starting Online Bakery ...
java -cp out OnlineBakeryComplete
