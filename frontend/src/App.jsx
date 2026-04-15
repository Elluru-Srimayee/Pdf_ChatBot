import React, { useState, useRef, useEffect, useCallback } from 'react';
import { v4 as uuid } from 'uuid';
import ReactMarkdown from 'react-markdown';
import { uploadPdf, sendChat } from './services/api';
import './App.css';

const BOT = 'assistant';
const USER = 'user';

function App() {
  const [sessionId, setSessionId] = useState(null);
  const [messages, setMessages]   = useState([]);
  const [input, setInput]         = useState('');
  const [uploading, setUploading] = useState(false);
  const [thinking, setThinking]   = useState(false);
  const [docReady, setDocReady]   = useState(false);
  const [docName, setDocName]     = useState('');
  const [dragOver, setDragOver]   = useState(false);
  const [error, setError]         = useState('');

  const fileRef    = useRef();
  const bottomRef  = useRef();
  const inputRef   = useRef();

  // Auto-scroll to bottom on new messages
  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages, thinking]);

  const addMessage = (role, content, extra = {}) => {
    setMessages(prev => [...prev, { role, content, timestamp: Date.now(), ...extra }]);
  };

  // ── Upload handler ─────────────────────────────────────────────
  const handleUpload = useCallback(async (file) => {
    if (!file || file.type !== 'application/pdf') {
      setError('Please upload a valid PDF file.');
      return;
    }
    setError('');
    setUploading(true);
    setDocReady(false);
    setMessages([]);

    try {
      const res = await uploadPdf(file, sessionId);
      const { sessionId: newSessionId, fileName, totalChunks, totalPages, message } = res.data;
      setSessionId(newSessionId);
      setDocName(fileName);
      setDocReady(true);
      addMessage(BOT,
        `✅ **${fileName}** has been analysed into **${totalChunks} chunks** across **${totalPages} pages**.\n\n${message}`
      );
    } catch (err) {
      const msg = err.response?.data?.error || 'Failed to process the PDF. Please try again.';
      setError(msg);
      addMessage(BOT, `❌ ${msg}`);
    } finally {
      setUploading(false);
    }
  }, [sessionId]);

  const onFileChange = (e) => {
    const file = e.target.files?.[0];
    if (file) handleUpload(file);
    e.target.value = '';
  };

  const onDrop = (e) => {
    e.preventDefault();
    setDragOver(false);
    const file = e.dataTransfer.files?.[0];
    if (file) handleUpload(file);
  };

  // ── Chat handler ───────────────────────────────────────────────
  const handleSend = async () => {
    const question = input.trim();
    if (!question || !docReady || thinking) return;

    setInput('');
    addMessage(USER, question);
    setThinking(true);
    setError('');

    // Build history (exclude latest user msg — it's the current question)
    const history = messages.map(m => ({
      role: m.role,
      content: m.content,
      timestamp: m.timestamp,
    }));

    try {
      const res = await sendChat(sessionId, question, history);
      const { answer, foundInDocument } = res.data;
      addMessage(BOT, answer, { foundInDocument });
    } catch (err) {
      const msg = err.response?.data?.error || 'Something went wrong. Please try again.';
      addMessage(BOT, `❌ ${msg}`);
    } finally {
      setThinking(false);
      setTimeout(() => inputRef.current?.focus(), 100);
    }
  };

  const onKeyDown = (e) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault();
      handleSend();
    }
  };

  return (
    <div className="app">
      {/* ── Sidebar ─────────────────────────────────────── */}
      <aside className="sidebar">
        <div className="sidebar-logo">
          <span className="logo-icon">📄</span>
          <span className="logo-text">PDF Chat</span>
        </div>

        <div
          className={`upload-zone ${dragOver ? 'drag-over' : ''} ${uploading ? 'uploading' : ''}`}
          onClick={() => !uploading && fileRef.current?.click()}
          onDragOver={(e) => { e.preventDefault(); setDragOver(true); }}
          onDragLeave={() => setDragOver(false)}
          onDrop={onDrop}
        >
          <input ref={fileRef} type="file" accept=".pdf" onChange={onFileChange} hidden />
          {uploading ? (
            <>
              <div className="spinner" />
              <p className="upload-label">Analysing document…</p>
            </>
          ) : (
            <>
              <span className="upload-icon">⬆</span>
              <p className="upload-label">
                {docReady ? 'Upload a new PDF' : 'Drop PDF here or click to browse'}
              </p>
            </>
          )}
        </div>

        {docReady && (
          <div className="doc-badge">
            <span className="doc-icon">📋</span>
            <span className="doc-name" title={docName}>{docName}</span>
            <span className="doc-ready">Ready</span>
          </div>
        )}

        {error && <div className="error-box">{error}</div>}

        <div className="sidebar-footer">
          <p>Powered by</p>
          <p><strong>Ollama · ChromaDB · PDFBox</strong></p>
          <p>Answers are strictly from your document.</p>
        </div>
      </aside>

      {/* ── Main chat area ──────────────────────────────── */}
      <main className="chat-area">
        <header className="chat-header">
          <h1>PDF Document Assistant</h1>
          {docReady && <span className="header-doc">📋 {docName}</span>}
        </header>

        <div className="messages">
          {messages.length === 0 && !uploading && (
            <div className="empty-state">
              <div className="empty-icon">💬</div>
              <h2>Upload a PDF to get started</h2>
              <p>Ask questions about any document — reports, papers, contracts, manuals.</p>
              <p>All answers come strictly from your document.</p>
            </div>
          )}

          {messages.map((msg, i) => (
            <div key={i} className={`message ${msg.role}`}>
              <div className="avatar">
                {msg.role === USER ? '👤' : '🤖'}
              </div>
              <div className="bubble">
                <ReactMarkdown>{msg.content}</ReactMarkdown>
                {msg.role === BOT && msg.foundInDocument === false && (
                  <div className="not-found-tag">⚠ Not found in document</div>
                )}
              </div>
            </div>
          ))}

          {thinking && (
            <div className="message assistant">
              <div className="avatar">🤖</div>
              <div className="bubble thinking">
                <span /><span /><span />
              </div>
            </div>
          )}

          <div ref={bottomRef} />
        </div>

        {/* ── Input bar ─────────────────────────────────── */}
        <div className={`input-bar ${!docReady ? 'disabled' : ''}`}>
          <textarea
            ref={inputRef}
            rows={1}
            value={input}
            onChange={(e) => setInput(e.target.value)}
            onKeyDown={onKeyDown}
            placeholder={docReady ? 'Ask a question about your document…' : 'Upload a PDF first…'}
            disabled={!docReady || thinking}
          />
          <button
            className="send-btn"
            onClick={handleSend}
            disabled={!docReady || thinking || !input.trim()}
            title="Send (Enter)"
          >
            {thinking ? <span className="btn-spinner" /> : '➤'}
          </button>
        </div>
      </main>
    </div>
  );
}

export default App;
