# PowerShell 1-Click Run Script
$ErrorActionPreference = "Stop"

Write-Host "==================================================================" -ForegroundColor Cyan
Write-Host "  ShopEasy E-Commerce (Java Servlets) - Starting Development Server" -ForegroundColor Cyan
Write-Host "==================================================================" -ForegroundColor Cyan

$jdkBin = "C:\Program Files\Java\jdk-25\bin"
if (-not (Test-Path "$jdkBin\javac.exe")) {
    $jdkBin = "C:\Program Files\Java\jdk-21\bin"
}
if (-not (Test-Path "$jdkBin\javac.exe")) {
    $javacCmd = Get-Command javac -ErrorAction SilentlyContinue
    if ($javacCmd) {
        $jdkBin = Split-Path (Split-Path $javacCmd.Source)
    } else {
        Write-Error "JDK javac.exe not found! Please ensure Java JDK is installed."
        exit 1
    }
}

$servletJar = "lib\jakarta.servlet-api-6.0.0.jar"
if (-not (Test-Path $servletJar)) {
    $servletJar = "$env:USERPROFILE\.m2\repository\jakarta\servlet\jakarta.servlet-api\6.0.0\jakarta.servlet-api-6.0.0.jar"
}

if (-not (Test-Path "target\classes")) {
    New-Item -ItemType Directory -Path "target\classes" -Force | Out-Null
}

Write-Host "[1/3] Compiling Java source files..." -ForegroundColor Green
$srcFiles = Get-ChildItem -Path "src\main\java" -Recurse -Filter "*.java" | Select-Object -ExpandProperty FullName
$cp = "$servletJar;lib\mysql-connector-j-8.0.33.jar"
& "$jdkBin\javac.exe" -cp $cp -d "target\classes" $srcFiles

Write-Host "[2/3] Compilation completed successfully!" -ForegroundColor Green
Write-Host "[3/3] Starting web server..." -ForegroundColor Green

# Open browser in background after 1.5s
Start-Job -ScriptBlock {
    Start-Sleep -Milliseconds 1500
    Start-Process "http://localhost:8081/ecommerce/home"
} | Out-Null

# Start server
& "$jdkBin\java.exe" -cp "target\classes;$cp" com.ecommerce.server.DevServer

