@echo off
setlocal
cd /d "%~dp0"
chcp 65001 >nul 2>nul

if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" set "PATH=%JAVA_HOME%\bin;%PATH%"

echo ========================================
echo       ONLINE BAKERY ORDERING SYSTEM
echo ========================================
 echo.

where javac >nul 2>nul
if errorlevel 1 (
    echo ERROR: Java JDK compiler javac was not found.
    echo Install a full JDK such as JDK 21, then reopen this window.
    echo If it is already installed, set JAVA_HOME to the JDK folder.
    echo Example: C:\Program Files\Java\jdk-21
    echo.
    echo Check using: javac -version
    pause
    exit /b 1
)

where java >nul 2>nul
if errorlevel 1 (
    echo ERROR: Java runtime java was not found in PATH.
    echo Set JAVA_HOME to your JDK folder and add its bin folder to PATH.
    pause
    exit /b 1
)

if not exist src\Main.java (
    echo ERROR: src\Main.java was not found.
    echo Extract the complete ZIP and run this file from the BakeryOrdering folder.
    pause
    exit /b 1
)

if not exist database mkdir database
if not exist images (
    echo ERROR: The images folder is missing. Extract the complete ZIP again.
    pause
    exit /b 1
)

if exist out rmdir /s /q out
mkdir out

echo Compiling application...
javac -encoding UTF-8 -source 8 -target 8 -d out src\*.java
if errorlevel 1 (
    echo.
    echo ERROR: Compilation failed. Copy the compiler output above when asking for help.
    pause
    exit /b 1
)

echo.
echo Starting Online Bakery...
echo Close the bakery application window to stop the program.
echo.
java -Dfile.encoding=UTF-8 -cp "out;.;lib\*" Main
set APP_EXIT=%ERRORLEVEL%
if not "%APP_EXIT%"=="0" (
    echo.
    echo Application exited with code %APP_EXIT%.
    pause
)
exit /b %APP_EXIT%
