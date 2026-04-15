# 🚀 PDF Chatbot - Quick Start

## ✅ What's Already Done
- ✓ Backend compiled and JAR created
- ✓ Frontend dependencies installed  
- ✓ All code fixes applied

## 📋 What You Need to Install

### 1. **Ollama** (LLM - No admin needed!)
- Download: https://ollama.ai
- Run: `ollama serve` in terminal
- In another terminal:
  ```
  ollama pull llama3
  ollama pull nomic-embed-text
  ```

### 2. **ChromaDB** (Vector Database - No admin needed!)

**Option A:** Using Python
```bash
pip install chroma-core uvicorn
chroma run --host 0.0.0.0 --port 8000
```

**Option B:** Using Docker (if available)
```bash
docker run -p 8000:8000 chromadb/chroma:latest
```

**Option C:** Standalone (download from GitHub releases)

---

## 🎯 How to Start the App

### Method 1: PowerShell Script (Easiest)
```powershell
cd c:\Users\2000112408\OneDrive\ -\ Hexaware\ Technologies\Documents\Java\pdf-chatbot
.\start-app.ps1
```

### Method 2: Manual (One Terminal Per Service)

**Terminal 1 - Ollama:**
```bash
ollama serve
```

**Terminal 2 - ChromaDB:**
```bash
chroma run --host 0.0.0.0 --port 8000
```

**Terminal 3 - Backend:**
```bash
cd backend
java -jar target/backend-0.0.1-SNAPSHOT.jar
```

**Terminal 4 - Frontend:**
```bash
cd frontend
npm run dev
```

---

## 🌐 Access the App

Once all services start:

- **Frontend:** http://localhost:5173
- **Backend API:** http://localhost:8080  
- **Backend Health:** http://localhost:8080/api/health

---

## 📝 Step-by-Step Usage

1. Open http://localhost:5173 in browser
2. Click "Upload PDF" or drag & drop a PDF file
3. Wait for processing (extracting text, creating embeddings)
4. Start asking questions about the PDF
5. AI responds with relevant excerpts from the document

---

## 🔧 Configuration Files

**Backend Config:** `backend/src/main/resources/application.properties`
```properties
server.port=8080
ollama.base-url=http://localhost:11434
ollama.model=llama3
ollama.embedding-model=nomic-embed-text
```

**Frontend Config:** `frontend/src/services/api.js`
```javascript
const API_BASE_URL = 'http://localhost:8080';
```

---

## ⚠️ Troubleshooting

| Issue | Solution |
|-------|----------|
| "Port already in use" | Change port in config files |
| "Cannot connect to Ollama" | Ensure `ollama serve` is running |
| "ChromaDB connection refused" | Start ChromaDB service |
| "CORS errors" | Backend may not be running on port 8080 |
| "PDF upload fails" | Check file size < 50MB |

---

## 📊 What's Running Where

```
Your Browser
    ↓
Frontend (React) - Port 5173
    ↓
Backend (Java/Spring) - Port 8080
    ↓
├─ Ollama (LLM) - Port 11434
└─ ChromaDB (Vector DB) - Port 8000
```

---

## 💡 How It Works

1. **Upload PDF** → Backend extracts text and splits into chunks
2. **Generate Embeddings** → Each chunk converted to vector via Ollama
3. **Store in Vector DB** → ChromaDB stores embeddings for fast retrieval
4. **Ask Question** → User question converted to embedding
5. **Semantic Search** → ChromaDB finds most relevant chunks
6. **Generate Answer** → Ollama LLM generates answer based on context

---

## 🛑 Stopping Everything

Press `Ctrl+C` in each terminal or close the windows.

---

## 📚 More Details

See `STARTUP_GUIDE.md` for detailed setup instructions.

Enjoy your PDF Chatbot! 🎉
