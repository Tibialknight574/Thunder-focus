# Agatsuma Focus Suite - Run Script
# This script will attempt to build and run the JavaFX application.
#I used Copilot to help me make this one after setup maven
$ProjectDir = Get-Location
$JavaHome = $env:JAVA_HOME

Write-Host "--- Zenitsu Focus App: Lightning Start ---" -ForegroundColor Yellow

# Check if Maven is available
if (Get-Command "mvn" -ErrorAction SilentlyContinue) {
    Write-Host "[+] Maven found. Building and Running..." -ForegroundColor Cyan
    mvn clean javafx:run
} else {
    Write-Host "[!] Maven not found in PATH." -ForegroundColor Red
    Write-Host "Please follow these steps to see the app:" -ForegroundColor Grass
    Write-Host "1. Install Apache Maven (https://maven.apache.org/download.cgi)"
    Write-Host "2. Add the 'bin' folder to your Windows Path environment variable."
    Write-Host "3. Run 'mvn javafx:run' in this directory."
    
    $Choice = Read-Host "Would you like me to try running it via direct Java commands? (Requires JavaFX SDK) [y/n]"
    if ($Choice -eq "y") {
        Write-Host "Attempting direct execution..."
        # This part requires the user to have JavaFX SDK downloaded and pointed to
        Write-Host "Please set the JFX_PATH variable to your JavaFX 'lib' folder first."
    }
}

Write-Host "--- Godspeed! ---" -ForegroundColor Yellow
Pause
