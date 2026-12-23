@echo off
setlocal
cd /d "%~dp0"
chcp 65001 >nul 2>nul

if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" set "PATH=%JAVA_HOME%\bin;%PATH%"

where javac >nul 2>nul
if errorlevel 1 (
    echo ERROR: A Java JDK compiler javac was not found.
    pause
    exit /b 1
)

where java >nul 2>nul
if errorlevel 1 (
    echo ERROR: Java runtime java was not found in PATH.
    pause
    exit /b 1
)

if exist test-out rmdir /s /q test-out
mkdir test-out

echo Compiling application and all test classes...
javac -encoding UTF-8 -source 8 -target 8 -d test-out src\*.java tests\*.java
if errorlevel 1 goto test_failed

echo.
echo Running domain-model tests...
java -Dfile.encoding=UTF-8 -cp "test-out;.;lib\*" DomainModelSmokeTest
if errorlevel 1 goto test_failed

echo.
echo Running project startup checks...
java -Dfile.encoding=UTF-8 -Djava.awt.headless=true -cp "test-out;.;lib\*" ProjectStartupSmokeTest
if errorlevel 1 goto test_failed

echo.
echo Running screen-level black-box tests...
java -Dfile.encoding=UTF-8 -Djava.awt.headless=true -cp "test-out;.;lib\*" ScreenBlackBoxTestSuite
if errorlevel 1 goto test_failed

echo.
echo SUCCESS: All project and screen-level black-box tests passed.
pause
exit /b 0

:test_failed
echo.
echo ERROR: A project test failed. Read the message above.
pause
exit /b 1
