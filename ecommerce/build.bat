@echo off
setlocal

echo ===================================================
echo  Building E-Commerce Application (Java Servlets)
echo ===================================================

rem Check if mvn is installed
where mvn >nul 2>&1
if %ERRORLEVEL% equ 0 (
    echo Maven found. Building using Maven...
    mvn clean package
    goto done
)

echo Maven not found in PATH. Building using JDK javac...
rem Look for JDK javac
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
    exit /b 1
)

set "SERVLET_JAR=lib\jakarta.servlet-api-6.0.0.jar"
if not exist "%SERVLET_JAR%" (
    set "SERVLET_JAR=%USERPROFILE%\.m2\repository\jakarta\servlet\jakarta.servlet-api\6.0.0\jakarta.servlet-api-6.0.0.jar"
)

rem Create build folders
if exist "target" rmdir /s /q "target"
mkdir "target\ecommerce\WEB-INF\classes" 2>nul
mkdir "target\ecommerce\WEB-INF\lib" 2>nul
if exist "lib\mysql-connector-j-8.0.33.jar" copy /y "lib\mysql-connector-j-8.0.33.jar" "target\ecommerce\WEB-INF\lib\" >nul

rem Copy webapp files
copy /y "src\main\webapp\index.html" "target\ecommerce\index.html" >nul
copy /y "src\main\webapp\WEB-INF\web.xml" "target\ecommerce\WEB-INF\web.xml" >nul

rem Find all Java files
dir /s /b "src\main\java\*.java" > "target\sources.txt"

echo Compiling Java source files...
"%JAVAC_BIN%javac.exe" -cp "%SERVLET_JAR%;lib\mysql-connector-j-8.0.33.jar" -d "target\ecommerce\WEB-INF\classes" @"target\sources.txt"
if %ERRORLEVEL% neq 0 (
    echo Compilation failed!
    exit /b 1
)

echo Packaging into target\ecommerce.war...
pushd "target\ecommerce"
"%JAVAC_BIN%jar.exe" -cvf "..\ecommerce.war" . >nul
popd

echo.
echo Build SUCCESSFUL!
echo WAR file created: target\ecommerce.war
echo You can deploy this WAR file directly into Tomcat's webapps directory.

:done
pause

