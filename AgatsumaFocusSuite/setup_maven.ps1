# Setup Maven for Agatsuma Focus Suite
# This script downloads, extracts, and adds Maven to your PATH automatically.
# I used Copilot to create this since i didnt fully understand it
$MavenUrl = "https://dlcdn.apache.org/maven/maven-3/3.9.14/binaries/apache-maven-3.9.14-bin.zip"
$InstallDir = "C:\Maven"
$ZipFile = "$env:TEMP\apache-maven.zip"

Write-Host "--- Zenitsu Focus App: Maven Summoning ---" -ForegroundColor Yellow

# 1. Create directory
if (!(Test-Path $InstallDir)) {
    Write-Host "[+] Creating installation directory at $InstallDir..." -ForegroundColor Cyan
    New-Item -ItemType Directory -Path $InstallDir -Force | Out-Null
}

# 2. Download Maven
Write-Host "[+] Downloading Maven from $MavenUrl..." -ForegroundColor Cyan
Invoke-WebRequest -Uri $MavenUrl -OutFile $ZipFile

# 3. Extract Maven
Write-Host "[+] Extracting Maven..." -ForegroundColor Cyan
Expand-Archive -Path $ZipFile -DestinationPath $InstallDir -Force

# 4. Find the bin directory
$MavenBin = Get-ChildItem -Path $InstallDir -Filter "bin" -Recurse | Select-Object -First 1
if ($null -eq $MavenBin) {
    Write-Host "[!] Could not find Maven bin directory." -ForegroundColor Red
    return
}

$BinPath = $MavenBin.FullName

# 5. Add to User PATH
Write-Host "[+] Adding $BinPath to User PATH..." -ForegroundColor Cyan
$CurrentPath = [Environment]::GetEnvironmentVariable("Path", "User")
if ($CurrentPath -notlike "*$BinPath*") {
    [Environment]::SetEnvironmentVariable("Path", $CurrentPath + ";" + $BinPath, "User")
    Write-Host "[+] PATH updated successfully! (Please restart your terminal/IDE for changes to take effect)" -ForegroundColor Grass
} else {
    Write-Host "[+] Maven bin is already in your PATH." -ForegroundColor Gray
}

Write-Host "--- Setup Complete! Run 'mvn -version' in a new terminal to verify. ---" -ForegroundColor Yellow
Pause
