# PDF Chatbot - Startup Guide

## Prerequisites
- Java 17+ ✅ (installed)
- Node.js + npm ✅ (installed)
- Ollama (LLM engine)
- ChromaDB (Vector database)

---

## Step 1: Start Ollama

Ollama is the LLM engine that powers the chatbot.

**Download & Install:** https://ollama.ai

**Start Ollama:**
```bash
ollama serve
```

**Pull the required models:**
Open a new terminal and run:
```bash
ollama pull llama3
ollama pull nomic-embed-text
```

---

## Step 2: Start ChromaDB

ChromaDB is the vector database that stores PDF embeddings.

**Option A: Using Python (if installed)**
```bash
pip install chroma-core uvicorn
chroma run --host 0.0.0.0 --port 8000
```

**Option B: Using Docker (if available)**
```bash
docker run -p 8000:8000 chromadb/chroma:latest
```

**Option C: Pre-built Chroma Server**
Download from: https://github.com/chroma-core/chroma/releases

---

## Step 3: Start Backend (Java/Spring Boot)

```bash
cd backend

# Option A: Run the JAR directly
java -jar target/backend-0.0.1-SNAPSHOT.jar

# Option B: Run with Maven
mvn spring-boot:run
```

Backend will start at: **http://localhost:8080**

---

## Step 4: Start Frontend (React)

Open a new terminal:

```bash
cd frontend

# Development server (with hot reload)
npm run dev

# Or production build
npm run build
npm run preview
```

Frontend will be available at: **http://localhost:5173**

---

## Architecture Overview

```
┌─ Frontend (React) ───────┬─ Backend (Spring Boot) ─────┐
│  Port 5173              │  Port 8080                  │
│                         │                              │
│  Upload PDF ──────────→ POST /api/upload              │
│  Chat with Bot ────────→ POST /api/chat               │
│                         │                              │
│                         ├─→ Ollama (LLM)              │
│                         │   Port 11434                │
│                         │                              │
│                         ├─→ ChromaDB (Vector DB)      │
│                         │   Port 8000                 │
│                         │                              │
​└─────────────────────────┴──────────────────────────────┘
```

---

## Configuration

Edit `backend/src/main/resources/application.properties` to change:
- `ollama.base-url` - URL of Ollama service
- `ollama.model` - LLM model to use
- `server.port` - Backend port

Edit `frontend/src/services/api.js` to change:
- `API_BASE_URL` - Backend API endpoint

---

## Troubleshooting

### Backend won't start
- Check if port 8080 is available
- Verify Ollama is running: `http://localhost:11434`
- Verify ChromaDB is running: `http://localhost:8000`

### Frontend won't load data
- Check browser console for CORS errors
- Verify backend is running: `http://localhost:8080/api/health`

### PDF upload fails
- Check file size (max 50MB set in config)
- Verify Ollama models are pulled (`ollama list`)

---

## Stopping Services

Press `Ctrl+C` in each terminal to stop:
1. Frontend (React dev server)
2. Backend (Spring Boot)
3. ChromaDB
4. Ollama

---

## Next Steps

1. Open http://localhost:5173 in browser
2. Upload a PDF file
3. Ask questions about the PDF content
4. The app will retrieve relevant sections and generate answers using Ollama

Enjoy! 🚀
