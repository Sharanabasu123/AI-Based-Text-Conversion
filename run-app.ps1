# run-app.ps1
# This script starts the Tomcat server using Maven and opens the browser automatically.

Write-Host "Starting SmartContentConverter on http://localhost:8080/..." -ForegroundColor Cyan

# Start the browser in the background after a short delay
Start-Job -ScriptBlock {
    Start-Sleep -Seconds 8
    Start-Process "http://localhost:8080/"
} | Out-Null

# Run the Tomcat Maven plugin
mvn clean tomcat7:run
