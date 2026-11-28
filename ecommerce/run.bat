@echo off
setlocal enabledelayedexpansion

echo ==================================================================
echo   ShopEasy E-Commerce (Java Servlets) - Starting Development Server
echo ==================================================================

rem Find javac and java
set "JAVAC_BIN="
where javac >nul 2>&1
if %ERRORLEVEL% equ 0 (
    for /f "delims=" %%I in ('where javac') do (
        set "JAVAC_BIN=%%~dpI"
        goto found_javac
    )
)
:found_javac
if "%JAVAC_BIN%"=="" (
    if exist "C:\Program Files\Java\jdk-25\bin\javac.exe" (
        set "JAVAC_BIN=C:\Program Files\Java\jdk-25\bin\"
    )
    if exist "C:\Program Files\Java\jdk-21\bin\javac.exe" (
        set "JAVAC_BIN=C:\Program Files\Java\jdk-21\bin\"
    )
)

if "%JAVAC_BIN%"=="" (
    echo Error: JDK javac.exe not found!
    echo Please make sure Java JDK 11 or higher is installed.
    pause
    exit /b 1
)

set "SERVLET_JAR=lib\jakarta.servlet-api-6.0.0.jar"
if not exist "%SERVLET_JAR%" (
    if exist "%USERPROFILE%\.m2\repository\jakarta\servlet\jakarta.servlet-api\6.0.0\jakarta.servlet-api-6.0.0.jar" (
        set "SERVLET_JAR=%USERPROFILE%\.m2\repository\jakarta\servlet\jakarta.servlet-api\6.0.0\jakarta.servlet-api-6.0.0.jar"
    )
)

rem Create target classes directory
if not exist "target\classes" mkdir "target\classes"

echo [1/3] Compiling Java classes...
dir /s /b "src\main\java\*.java" > "target\sources.txt"
"%JAVAC_BIN%javac.exe" -cp "%SERVLET_JAR%;lib\mysql-connector-j-8.0.33.jar" -d "target\classes" @"target\sources.txt"

if %ERRORLEVEL% neq 0 (
    echo Compilation failed!
    pause
    exit /b 1
)

echo [2/3] Compilation successful!
echo [3/3] Launching web server and opening browser...

rem Launch default browser after 1 second
start "" cmd /c "timeout /t 2 /nobreak >nul & start http://localhost:8081/ecommerce/home"

rem Run the server
"%JAVAC_BIN%java.exe" -cp "target\classes;%SERVLET_JAR%;lib\mysql-connector-j-8.0.33.jar" com.ecommerce.server.DevServer

pause

