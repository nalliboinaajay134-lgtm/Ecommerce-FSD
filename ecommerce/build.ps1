# PowerShell build script for E-Commerce Servlet App
$ErrorActionPreference = "Stop"

Write-Host "===================================================" -ForegroundColor Cyan
Write-Host " Building E-Commerce Application (Java Servlets)" -ForegroundColor Cyan
Write-Host "===================================================" -ForegroundColor Cyan

# Check if Maven is available
if (Get-Command mvn -ErrorAction SilentlyContinue) {
    Write-Host "Building with Maven..." -ForegroundColor Green
    mvn clean package
    exit $LASTEXITCODE
}

Write-Host "Maven not found in PATH. Building with JDK..." -ForegroundColor Yellow

$jdkBin = "C:\Program Files\Java\jdk-25\bin"
if (-not (Test-Path "$jdkBin\javac.exe")) {
    $jdkBin = "C:\Program Files\Java\jdk-21\bin"
}
if (-not (Test-Path "$jdkBin\javac.exe")) {
    $javacCmd = Get-Command javac -ErrorAction SilentlyContinue
    if ($javacCmd) {
        $jdkBin = Split-Path (Split-Path $javacCmd.Source)
    } else {
        Write-Error "JDK javac.exe not found!"
        exit 1
    }
}

$servletJar = "lib\jakarta.servlet-api-6.0.0.jar"
if (-not (Test-Path $servletJar)) {
    $servletJar = "$env:USERPROFILE\.m2\repository\jakarta\servlet\jakarta.servlet-api\6.0.0\jakarta.servlet-api-6.0.0.jar"
}

# Prepare target directory
if (Test-Path "target") { Remove-Item -Recurse -Force "target" }
New-Item -ItemType Directory -Path "target\ecommerce\WEB-INF\classes" -Force | Out-Null
New-Item -ItemType Directory -Path "target\ecommerce\WEB-INF\lib" -Force | Out-Null
if (Test-Path "lib\mysql-connector-j-8.0.33.jar") {
    Copy-Item "lib\mysql-connector-j-8.0.33.jar" "target\ecommerce\WEB-INF\lib\" -Force
}

# Copy webapp assets (web.xml and index.html)
Copy-Item -Path "src\main\webapp\*" -Destination "target\ecommerce\" -Recurse -Force

# Compile source files
$srcFiles = Get-ChildItem -Path "src\main\java" -Recurse -Filter "*.java" | Select-Object -ExpandProperty FullName
Write-Host "Compiling $($srcFiles.Count) Java files..." -ForegroundColor Green
$cp = "$servletJar;lib\mysql-connector-j-8.0.33.jar"
& "$jdkBin\javac.exe" -cp $cp -d "target\ecommerce\WEB-INF\classes" $srcFiles

# Package WAR
Write-Host "Packaging WAR..." -ForegroundColor Green
& "$jdkBin\jar.exe" -cvf "target\ecommerce.war" -C "target\ecommerce" . | Out-Null

$war = Get-Item "target\ecommerce.war"
Write-Host "`nBUILD SUCCESSFUL!" -ForegroundColor Green
Write-Host "Generated: $($war.FullName) ($([math]::Round($war.Length / 1KB, 2)) KB)" -ForegroundColor Cyan
Write-Host "Ready to deploy into Apache Tomcat 'webapps' folder." -ForegroundColor Yellow

