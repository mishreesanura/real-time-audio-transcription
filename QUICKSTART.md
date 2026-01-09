# Quick Start Guide

## 🚀 Get Started in 5 Minutes

### Step 1: Install Frontend Dependencies

```bash
cd frontend
npm install
```

### Step 2: Set Up Google Cloud Credentials

1. **Get Your Credentials:**

   - Go to [Google Cloud Console](https://console.cloud.google.com)
   - Create/select a project
   - Enable "Vertex AI API"
   - Create a service account key (JSON)

2. **Set Environment Variables (PowerShell):**

```powershell
$env:GOOGLE_APPLICATION_CREDENTIALS="C:\path\to\credentials.json"
$env:GEMINI_PROJECT_ID="your-project-id"
$env:GEMINI_LOCATION="us-central1"
```

### Step 3: Start Backend

```bash
cd backend
mvn spring-boot:run
```

### Step 4: Start Frontend

```bash
cd frontend
npm run dev
```

### Step 5: Test the Application

1. Open browser: `http://localhost:3000`
2. Click "Start Recording"
3. Allow microphone access
4. Speak and watch transcription appear!

## 🔍 Verify Setup

**Backend is running:**

- You should see: `Started AudioTranscriptionApplication`
- Port 8080 should be listening

**Frontend is running:**

- You should see: `Local: http://localhost:3000`
- Browser opens automatically

**Connection status:**

- Green dot = Connected ✅
- Red dot = Error ❌
- Gray dot = Disconnected

## ⚠️ Common Issues

**Problem:** "Cannot find module 'react'"
**Solution:** Run `npm install` in frontend directory

**Problem:** WebSocket connection failed
**Solution:** Make sure backend is running on port 8080

**Problem:** Microphone permission denied
**Solution:** Check browser settings and grant permission

**Problem:** Transcription not working
**Solution:** Verify Google Cloud credentials are set correctly

## 📊 Expected Behavior

1. **Visual Feedback:**

   - Circular equalizer animates with your voice
   - Bars change color and height based on frequency
   - Smooth 60FPS animation

2. **Audio Processing:**

   - Audio chunks sent every 500ms
   - Buffer processed every 2 seconds or 256KB
   - Transcription appears in real-time

3. **Connection Status:**
   - Status indicator shows connection state
   - Logs visible in browser console (F12)
   - Backend logs show session activity

## 🎯 Test Commands

**Test Backend Health:**

```bash
# Should return WebSocket upgrade response
curl -i -N -H "Connection: Upgrade" -H "Upgrade: websocket" http://localhost:8080/stream-audio
```

**Check Dependencies:**

```bash
# Frontend
cd frontend && npm list react react-dom

# Backend
cd backend && mvn dependency:tree
```

## 💡 Pro Tips

- Open browser DevTools (F12) to see WebSocket messages
- Check backend logs for detailed transcription process
- Use Chrome/Edge for best Web Audio API support
- Speak clearly and at normal volume for best results
- First transcription may take a few seconds (cold start)
