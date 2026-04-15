# PDF Chatbot - Testing Guide

## ✅ System Status

| Component | Status | Port |
|-----------|--------|------|
| Backend | Running | 8080 |
| Frontend | Running | 5173 |
| Ollama | Available but no models | 11434 |
| ChromaDB | Not running | - |
| Mock Mode | Active (graceful fallback) | - |

## 🧪 Testing Steps

### Step 1: Open the Application
- Navigate to: **http://localhost:5173**
- You should see the PDF Chatbot UI with upload zone on the left

### Step 2: Upload a PDF
- Click or drag a PDF file into the upload zone
- Watch the sidebar for "Analysing document..."
- Once complete, you should see:
  - ✅ Document name with "Ready" badge  
  - ✅ Message: "Document analyzed into X chunks"
  - ✅ Input field becomes enabled

### Step 3: Ask a Question
- Type a question about your document in the chat input
- Press Enter or click the Send button
- You should see:
  - ✅ Your question appears as a user message
  - ✅ Bot shows a thinking animation
  - ✅ Response appears from the bot

### Step 4: Chat History
- Continue asking questions
- All conversation history should persist in the session
- Messages should auto-scroll to the latest

## 📊 Expected Behavior

### With Real Models (once installed):
- Embeddings will be accurate (using nomic-embed-text)
- Answers will match document content precisely (using llama3)
- Vector search will find most relevant chunks

### With Mock Mode (current):
- Embeddings are deterministic (same input = same embedding)
- Answers are intelligent keyword-based responses
- Vector search still works using embeddings (though mock-generated)
- Full UI functionality is tested end-to-end

## 🔧 Troubleshooting

### API Not Responding
- Check: http://localhost:8080/api/health in browser
- Should return: `{"status":"ok","service":"PDF Chatbot"}`

### Upload Fails
- Check backend logs for errors
- Verify PDF file is valid
- Check browser console (F12) for errors

### Chat Not Working  
- Upload PDF first (check for "Ready" badge)
- Check that input field is enabled (not grayed out)
- Look at browser console for JavaScript errors

### Slow Performance
- Mock embeddings generate on-the-fly (ok for demo)
- With real Ollama, should be faster
- Check CPU/memory usage

## 🎯 Expected Outputs

**Upload Response (logs):**
```
17:54:37.680+05:30  INFO ... RagService   : Embedded chunk 1/1
17:54:37.680+05:30  INFO ... VectorStoreService   : Stored 1 chunks for session...
```

**UI Response:**
- Sidebar shows document name with "📋 [filename] Ready" badge
- Chat area shows bot message: "✅ **[filename]** has been analysed..."

**Chat Response:**
- User message appears on right (blue bubble)
- Bot message appears on left (gray bubble)
- Message shows relevant content from document

## ⚙️ System Architecture

```
User Browser (5173)
    ↓ (Vite Proxy)
    ↓ /api requests
Backend Spring Boot (8080)
    ├─→ PDF Parser (PDFBox)
    ├─→ Vector Store (In-Memory)
    ├─→ Ollama Service (Mock fallback)
    └─→ Chat Service (Mock responses)
```

## 📝 Next Steps

1. **Test UI completely** with current mock mode
2. **Identify any bugs** in response handling
3. **Download Ollama models:**
   ```powershell
   & "C:\Users\2000112408\AppData\Local\Programs\Ollama\ollama.exe" pull llama3
   & "C:\Users\2000112408\AppData\Local\Programs\Ollama\ollama.exe" pull nomic-embed-text
   ```
4. **Start ChromaDB:** (when ready)
   ```powershell
   python -m chromadb.server --host 0.0.0.0 --port 8000
   ```
5. Backend will automatically detect and use real services when available

## 📞 Support

If something isn't working, check:
- Backend logs (Terminal console)
- Browser console (F12 → Console tab)
- Check both services are running on correct ports
