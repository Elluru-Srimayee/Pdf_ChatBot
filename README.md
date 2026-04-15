# PDF Chatbot — Full Stack Application

A fully functional PDF document chatbot using RAG (Retrieval Augmented Generation).

**Features:**
- ✅ Upload any PDF file
- ✅ Ask questions about the document
- ✅ Get answers strictly from the PDF content
- ✅ Full conversation history
- ✅ Runs completely local (no cloud APIs)

---

## 🏗️ Architecture

```
┌─────────────────┐
│  React Frontend │  (Port 5173)
│  (Vite Dev)     │
└────────┬────────┘
         │ HTTP
         ↓
┌─────────────────────────┐
│ Spring Boot Backend     │  (Port 8080)
│ • PDF Parser (PDFBox)   │
│ • RAG Engine            │
│ • Session Manager       │
└────────┬────────────────┘
         │
    ┌────┴────┐
    ↓         ↓
┌────────┐  ┌──────────┐
│ Ollama │  │ ChromaDB │  (Optional - auto-fallback to in-memory)
│ 11434  │  │ 8000     │
└────────┘  └──────────┘
```

**Process Flow:**
1. **Upload PDF** → PDFBox parses → Chunks created → Embeddings generated
2. **Store** → Chunks + embeddings stored in vector store
3. **Ask Question** → Question embedded → Similar chunks retrieved
4. **Generate Answer** → Ollama LLM answers based on document context

---

## 📋 System Requirements

| Component | Version | Status |
|-----------|---------|--------|
| Java | 21+ | ✅ Required |
| Maven | 3.8+ | ✅ Required |
| Node.js | 18+ | ✅ Required |
| Python | 3.10+ | ✅ Required |
| Ollama | Latest | ✅ Optional (app works without) |

---

## 🚀 Quick Start (4 Simple Steps)

### **STEP 1: Download & Extract Project**

```powershell
# Navigate to project directory
cd "C:\Users\2000112408\OneDrive - Hexaware Technologies\Documents\Java\pdf-chatbot"
```

### **STEP 2: Open 4 Terminal Windows**

You need to run 4 services simultaneously. Open 4 separate PowerShell windows.

---

### **STEP 3: Run Each Service (Copy & Paste Commands)**

#### **Terminal 1 - Ollama Service**
```powershell
# This starts the LLM engine on port 11434
& "C:\Users\2000112408\AppData\Local\Programs\Ollama\ollama.exe" serve
```
**Expected Output:**
```
Ollama is running on 0.0.0.0:11434
```

#### **Terminal 2 - Backend (Spring Boot)**
```powershell
cd "C:\Users\2000112408\OneDrive - Hexaware Technologies\Documents\Java\pdf-chatbot\backend"
java -jar target/backend-0.0.1-SNAPSHOT.jar
```
**Expected Output:**
```
Started BackendApplication in XX seconds
Tomcat started on port 8080
```

#### **Terminal 3 - Frontend (React/Vite)**
```powershell
cd "C:\Users\2000112408\OneDrive - Hexaware Technologies\Documents\Java\pdf-chatbot\frontend"
npm run dev
```
**Expected Output:**
```
VITE ready in XXX ms
➜  Local:   http://localhost:5173/
```

#### **Terminal 4 - ChromaDB (Optional)**
```powershell
# Leave this terminal empty OR run ChromaDB if available:
# (ChromaDB is optional - app uses in-memory storage by default)
```

---

### **STEP 4: Open Application in Browser**

```
http://localhost:5173
```

---

## 📖 How to Use the Application

### **1. Upload a PDF**
- Click or drag a PDF file into the upload zone on the left sidebar
- Wait for "Analysing document..." message
- When complete, you'll see document name with "Ready" badge

### **2. Ask Questions**
- Type your question in the chat input box
- Press Enter or click Send button
- Bot will respond with answers from your PDF

### **3. Continue Conversation**
- Ask follow-up questions
- Chat history is maintained in the session
- Each PDF upload creates a new session

---

## 🔧 Before First Run: Build the Backend

**Only needed once:**

```powershell
cd "C:\Users\2000112408\OneDrive - Hexaware Technologies\Documents\Java\pdf-chatbot\backend"
mvn clean package -DskipTests
```

This creates the JAR file needed to run the backend.

---

## ⭐ Optional: Install Real Ollama Models

For intelligent AI responses (instead of demo mode):

```powershell
# Terminal 1 (in addition to or instead of serve):

# Download embedding model (274MB)
& "C:\Users\2000112408\AppData\Local\Programs\Ollama\ollama.exe" pull nomic-embed-text

# Download chat model (4.7GB) 
& "C:\Users\2000112408\AppData\Local\Programs\Ollama\ollama.exe" pull llama3

# Check models are installed
& "C:\Users\2000112408\AppData\Local\Programs\Ollama\ollama.exe" list
```

**Time:** 20-40 minutes (depending on internet speed)

Once installed, backend automatically uses real models!

---

## 🆘 Troubleshooting

### **Issue: "Address already in use" on port 8080/5173**
```
Solution: Another app is using that port. Either:
1. Close the other app
2. Or restart your computer
3. Or change port in config
```

### **Issue: "Cannot find java command"**
```
Solution: Java not installed or not in PATH
- Install Java 21: https://adoptium.net
- Add to PATH: https://www.java.com/en/download/help/path.html
```

### **Issue: Backend won't start with compilation errors**
```
Solution: Rebuild the project
cd backend
mvn clean package -DskipTests
```

### **Issue: Frontend shows blank page**
```
Solution: 
1. Hard refresh browser: Ctrl+F5
2. Check console: F12 → Console tab for errors
3. Check vite proxy is working
```

### **Issue: Ollama models won't download**
```
Solution: Network timeout (ISP throttling common)
- Try again later
- Use VPN if available
- App works fine with mock mode in the meantime
```

### **Issue: "Session not found" after uploading PDF**
```
Solution: This is fixed in current version, but if you see it:
1. Refresh browser
2. Upload PDF again
3. Wait for "Ready" badge before asking questions
```

---

## 📊 System Status Check

### **Test Backend Health**
```powershell
Invoke-WebRequest -UseBasicParsing http://localhost:8080/api/health
```
**Should return:**
```json
{"status":"ok","service":"PDF Chatbot"}
```

### **Test Ollama Running**
```powershell
Invoke-WebRequest -UseBasicParsing http://localhost:11434/api/tags
```
**Should return:** JSON with installed models

### **Check All Services**
| Service | Port | URL |
|---------|------|-----|
| Frontend | 5173 | http://localhost:5173 |
| Backend | 8080 | http://localhost:8080/api/health |
| Ollama | 11434 | http://localhost:11434/api/tags |

---

## 📁 Project Structure

```
pdf-chatbot/
├── backend/                    # Spring Boot API
│   ├── src/main/java/
│   │   └── com/pdfchat/backend/
│   │       ├── controller/     # REST endpoints
│   │       ├── service/        # Business logic
│   │       ├── model/          # Data models
│   │       └── config/         # Configuration
│   ├── pom.xml                 # Maven dependencies
│   └── target/
│       └── backend-0.0.1-SNAPSHOT.jar  # Built JAR
│
├── frontend/                   # React + Vite
│   ├── src/
│   │   ├── App.jsx            # Main component
│   │   ├── services/
│   │   │   └── api.js         # API calls
│   │   └── components/        # UI components
│   ├── package.json           # NPM dependencies
│   └── vite.config.js         # Vite configuration
│
└── README.md                   # This file
```

---

## 🔒 Technical Details

### **Backend Stack**
- **Framework:** Spring Boot 3.2.5
- **Language:** Java 21
- **PDF Processing:** PDFBox 2.0.29
- **Vector Search:** In-memory cosine similarity
- **Embedding:** Ollama (nomic-embed-text)
- **LLM:** Ollama (llama3)

### **Frontend Stack**
- **Framework:** React 18
- **Build Tool:** Vite 5
- **HTTP Client:** Axios
- **UI:** Custom CSS with responsive design

### **APIs Used**
```
POST   /api/upload          # Upload PDF
POST   /api/chat            # Send question
GET    /api/health          # System health
GET    /api/history/{id}    # Chat history
GET    /api/session/{id}    # Session info
DELETE /api/session/{id}    # Clear session
```

---

## 🎯 Demo vs Production

### **Demo Mode (Without Real Ollama Models)**
- ✅ PDFs parse perfectly
- ✅ Questions answered from document
- ✅ Full UI functional
- ⚠️ Shows "(Mock Response)" indicator
- ⚠️ Uses keyword matching instead of AI

### **Production Mode (With Real Ollama Models)**
- ✅ All demo features
- ✅ Real intelligent responses
- ✅ Semantic understanding
- ✅ No mock indicators
- ✅ Production-ready

---

## 📝 Example Session

```
User: Uploads "document.pdf"
↓
Backend: Parses 5 pages → Creates 10 chunks → Generates embeddings
↓
UI: "✅ document.pdf analysed into 10 chunks across 5 pages"
↓
User: "What is the main topic?"
↓
Backend: Searches chunks → Finds relevant content → Generates response
↓
Bot: "Based on your document: [intelligent answer]"
```

---

## 🐛 Known Issues & Limitations

### **Known Issues**
1. Large PDFs (100+ pages) may take time to process
2. Ollama model downloads can timeout on slow networks
3. ChromaDB setup optional (in-memory storage works fine)

### **Limitations**
- Answers limited to document content (by design, no hallucination)
- Conversation history stored in memory (lost on restart)
- Single user per session (not multi-user)

---

## 🚀 Performance Tips

1. **Smaller PDFs:** <20 pages process faster
2. **Ollama:** First request slower (model loading), subsequent faster
3. **Vector Search:** ~100ms-500ms per question (normal)
4. **Memory:** In-memory storage uses ~10-50MB per PDF

---

## 📞 Support

### **Issues?**
1. Check troubleshooting section above
2. Verify all 3-4 services running (Terminal, Backend, Frontend)
3. Check browser console (F12) for JavaScript errors
4. Check backend logs in terminal for server errors

### **Common Fixes**
- Hard refresh browser: **Ctrl+F5**
- Rebuild backend: **mvn clean package -DskipTests**
- Clear Vite cache: **rm -r frontend/node_modules/.vite**
- Restart services: **Kill and restart terminals**

---

## 📄 License

This project is provided as-is for educational purposes.

---

## ✅ Checklist Before Using

- [ ] Java 21+ installed
- [ ] Node.js 18+ installed
- [ ] Python 3.10+ installed
- [ ] Ollama installed (optional but recommended)
- [ ] Project extracted to Documents\Java\pdf-chatbot
- [ ] Backend built (mvn clean package)
- [ ] npm dependencies installed (npm install in frontend/)
- [ ] 4 terminal windows ready

---

**Ready to start?** Follow the **Quick Start** section above! 🎉

```bash
cd pdf-chatbot
docker-compose up -d

# Verify ChromaDB is running
curl http://localhost:8000/api/v1/heartbeat
```

### Step 3 — Start Spring Boot backend

```bash
cd pdf-chatbot/backend
mvn spring-boot:run
```

Backend starts on **http://localhost:8080**

### Step 4 — Start React frontend

```bash
cd pdf-chatbot/frontend
npm install
npm start
```

Frontend opens on **http://localhost:3000**

---

## Usage

1. Open **http://localhost:3000**
2. Click the upload zone or drag-and-drop a PDF
3. Wait for "Document analysed successfully" message
4. Type your question in the chat box and press Enter
5. The bot answers **only from your document** — if it cannot find the answer, it tells you

---

## API Endpoints

| Method | URL          | Description                          |
|--------|--------------|--------------------------------------|
| POST   | /api/upload  | Upload & analyse a PDF               |
| POST   | /api/chat    | Ask a question with session history  |
| GET    | /api/health  | Health check                         |

### Upload Request
```bash
curl -X POST http://localhost:8080/api/upload \
  -F "file=@yourfile.pdf"
```

### Chat Request
```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{
    "sessionId": "your-session-id",
    "question": "What is the main topic of this document?",
    "history": []
  }'
```

---

## Configuration

Edit `backend/src/main/resources/application.properties`:

```properties
# Switch LLM model
ollama.chat-model=llama3          # or mistral, phi3, gemma2

# Switch embedding model
ollama.embed-model=nomic-embed-text

# Chunk size (words per chunk)
chunking.size=500
chunking.overlap=100

# How many chunks to retrieve per question
rag.top-k=5
```

---

## Troubleshooting

| Problem                          | Fix                                                             |
|----------------------------------|-----------------------------------------------------------------|
| `ChromaDB not available`         | Run `docker-compose up -d` and wait 10 seconds                 |
| `Ollama embed failed`            | Run `ollama serve` and ensure models are pulled                 |
| PDF text extraction returns blank| PDF is likely scanned/image-based — needs OCR (not supported)  |
| Answers seem off-topic           | Try smaller `chunking.size` (e.g. 300) or larger `rag.top-k`   |
| Port 8080 already in use         | Change `server.port` in `application.properties`               |

---

## Project Structure

```
pdf-chatbot/
├── docker-compose.yml                  ← ChromaDB
├── README.md
├── backend/
│   ├── pom.xml
│   └── src/main/java/com/pdfchat/
│       ├── PdfChatbotApplication.java
│       ├── config/
│       │   └── CorsConfig.java
│       ├── controller/
│       │   └── ChatController.java     ← REST endpoints
│       ├── model/
│       │   ├── ChatMessage.java
│       │   ├── ChatRequest.java
│       │   └── ChatResponse.java
│       └── service/
│           ├── PdfService.java         ← PDF parsing + chunking
│           ├── OllamaService.java      ← Embed + Chat via Ollama
│           ├── VectorStoreService.java ← ChromaDB store/retrieve
│           └── RagService.java         ← RAG orchestration
└── frontend/
    ├── package.json
    └── src/
        ├── App.js                      ← Main chat UI
        ├── App.css
        ├── index.js
        └── services/
            └── api.js                  ← Axios API calls
```
