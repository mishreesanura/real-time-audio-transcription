# PowerShell Script to Start the Application

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Real-Time Audio Transcription Startup" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Check if environment variables are set
Write-Host "Checking Google Cloud credentials..." -ForegroundColor Yellow
if (-not $env:GOOGLE_APPLICATION_CREDENTIALS) {
  Write-Host "WARNING: GOOGLE_APPLICATION_CREDENTIALS not set!" -ForegroundColor Red
  Write-Host "Please set it before starting the backend:" -ForegroundColor Red
  Write-Host '  $env:GOOGLE_APPLICATION_CREDENTIALS="C:\path\to\credentials.json"' -ForegroundColor White
  Write-Host ""
}

if (-not $env:GEMINI_PROJECT_ID) {
  Write-Host "WARNING: GEMINI_PROJECT_ID not set!" -ForegroundColor Red
  Write-Host "Please set it before starting the backend:" -ForegroundColor Red
  Write-Host '  $env:GEMINI_PROJECT_ID="your-project-id"' -ForegroundColor White
  Write-Host ""
}

# Function to start backend
function Start-Backend {
  Write-Host "Starting Backend (Spring Boot)..." -ForegroundColor Green
  Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd backend; mvn spring-boot:run"
}

# Function to start frontend
function Start-Frontend {
  Write-Host "Starting Frontend (Vite + React)..." -ForegroundColor Green
  Start-Sleep -Seconds 3
  Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd frontend; npm run dev"
}

# Main menu
Write-Host "What would you like to do?" -ForegroundColor Cyan
Write-Host "1. Start Backend only" -ForegroundColor White
Write-Host "2. Start Frontend only" -ForegroundColor White
Write-Host "3. Start Both (Backend then Frontend)" -ForegroundColor White
Write-Host "4. Install Frontend Dependencies" -ForegroundColor White
Write-Host "5. Build Backend" -ForegroundColor White
Write-Host "Q. Quit" -ForegroundColor White
Write-Host ""

$choice = Read-Host "Enter your choice"

switch ($choice) {
  "1" {
    Start-Backend
    Write-Host "Backend starting in new window..." -ForegroundColor Green
  }
  "2" {
    Start-Frontend
    Write-Host "Frontend starting in new window..." -ForegroundColor Green
  }
  "3" {
    Start-Backend
    Write-Host "Waiting 10 seconds for backend to start..." -ForegroundColor Yellow
    Start-Sleep -Seconds 10
    Start-Frontend
    Write-Host "Both services starting!" -ForegroundColor Green
    Write-Host "Frontend: http://localhost:3000" -ForegroundColor Cyan
    Write-Host "Backend: http://localhost:8080" -ForegroundColor Cyan
  }
  "4" {
    Write-Host "Installing frontend dependencies..." -ForegroundColor Yellow
    cd frontend
    npm install
    cd ..
    Write-Host "Dependencies installed!" -ForegroundColor Green
  }
  "5" {
    Write-Host "Building backend..." -ForegroundColor Yellow
    cd backend
    mvn clean install
    cd ..
    Write-Host "Backend built!" -ForegroundColor Green
  }
  "Q" {
    Write-Host "Goodbye!" -ForegroundColor Cyan
    exit
  }
  default {
    Write-Host "Invalid choice!" -ForegroundColor Red
  }
}

Write-Host ""
Write-Host "Press any key to exit..." -ForegroundColor Gray
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")
