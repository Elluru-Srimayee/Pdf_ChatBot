import axios from 'axios';

const API = axios.create({ baseURL: '/api' });

export const uploadPdf = (file, sessionId) => {
  const form = new FormData();
  form.append('file', file);
  if (sessionId) form.append('sessionId', sessionId);
  return API.post('/upload', form, {
    headers: { 'Content-Type': 'multipart/form-data' },
  });
};

export const sendChat = (sessionId, question, history) =>
  API.post('/chat', { sessionId, question, history });

export const checkHealth = () => API.get('/health');
