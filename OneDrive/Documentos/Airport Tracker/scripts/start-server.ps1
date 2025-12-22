# PowerShell helper script to start Airport Tracker backend server on port 8080
# Usage: Right-click -> Run with PowerShell, or run: pwsh -File scripts/start-server.ps1

param(
    [int]$Port = 8080
)

Write-Host "Starting Airport Tracker backend on port $Port..." -ForegroundColor Cyan

# Navigate to project root
Set-Location "$PSScriptRoot\.."

# Run the server with Maven
mvn exec:java "-Dexec.args=--server --port $Port"