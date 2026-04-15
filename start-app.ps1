# PowerShell startup script for PDF Chatbot
# Run this script to start all services in separate windows

param(
    [switch]$SkipChroma = $false,
    [switch]$SkipOllama = $false
)

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
Write-Host "🚀 Starting PDF Chatbot..." -ForegroundColor Cyan
Write-Host ""

# Function to open new window and run command
function Start-InNewWindow {
    param(
        [string]$Title,
        [string]$WorkingDir,
        [string]$Command
    )
    
    $psPath = [System.Diagnostics.Process]::GetCurrentProcess().MainModule.FileName
    Start-Process -FilePath $psPath -ArgumentList "-NoExit", "-Command", "cd '$WorkingDir'; $Command" -WindowStyle Normal
    Write-Host "✓ Started: $Title" -ForegroundColor Green
    Start-Sleep -Milliseconds 500
}

# Step 1: Start ChromaDB (optional)
if (-not $SkipChroma) {
    Write-Host "1️⃣  Starting ChromaDB (Vector Database)..." -ForegroundColor Yellow
    Write-Host "   Ensure Python is installed or use: docker run -p 8000:8000 chromadb/chroma:latest" -ForegroundColor Gray
    Read-Host "   Press Enter when ChromaDB is running..."
}

# Step 2: Start Ollama (optional)
if (-not $SkipOllama) {
    Write-Host "2️⃣  Starting Ollama (LLM Engine)..." -ForegroundColor Yellow
    Write-Host "   Download from: https://ollama.ai" -ForegroundColor Gray
    $ollamaPath = "ollama serve"
    Start-InNewWindow -Title "Ollama" -WorkingDir $projectRoot -Command $ollamaPath
}

# Step 3: Start Backend
Write-Host "3️⃣  Starting Backend (Spring Boot)..." -ForegroundColor Yellow
$backendPath = Join-Path $projectRoot "backend"
Start-InNewWindow -Title "PDF Chatbot Backend" -WorkingDir $backendPath -Command "java -jar target/backend-0.0.1-SNAPSHOT.jar"
Start-Sleep -Seconds 3

# Step 4: Start Frontend
Write-Host "4️⃣  Starting Frontend (React)..." -ForegroundColor Yellow
$frontendPath = Join-Path $projectRoot "frontend"
Start-InNewWindow -Title "PDF Chatbot Frontend" -WorkingDir $frontendPath -Command "npm run dev"

Write-Host ""
Write-Host "✅ All services started!" -ForegroundColor Green
Write-Host ""
Write-Host "Access the application:" -ForegroundColor Cyan
Write-Host "  📱 Frontend: http://localhost:5173" -ForegroundColor White
Write-Host "  🔌 Backend:  http://localhost:8080" -ForegroundColor White
Write-Host "  🧠 Ollama:   http://localhost:11434" -ForegroundColor White
Write-Host "  📚 ChromaDB: http://localhost:8000" -ForegroundColor White
Write-Host ""
Write-Host "Health check:" -ForegroundColor Cyan
Write-Host "  curl http://localhost:8080/api/health" -ForegroundColor Gray
