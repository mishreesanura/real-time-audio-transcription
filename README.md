# Real-Time Audio Transcription Application

A high-performance real-time audio transcription system built with React, TypeScript, Spring Boot WebFlux, and Google Gemini AI.

## 🚀 Features

- **60FPS Circular Audio Visualizer**: Beautiful real-time audio visualization using Web Audio API
- **Real-Time Transcription**: Live audio transcription powered by Google Gemini AI
- **WebSocket Streaming**: Bi-directional audio/text streaming with low latency
- **Reactive Architecture**: Built with Spring WebFlux for maximum scalability
- **Modern UI**: Responsive design with Tailwind CSS

## 🏗️ Architecture

### Frontend

- **React 18** with TypeScript
- **Vite** for blazing-fast development
- **Tailwind CSS** for styling
- **Web Audio API** for audio capture and visualization
- **MediaRecorder API** for audio streaming
- **WebSocket** for real-time communication

### Backend

- **Spring Boot 3** with WebFlux (Reactive Stack)
- **Spring WebSocket** for bi-directional streaming
- **Google Vertex AI SDK** for Gemini integration
- **Reactor Core** for reactive programming
- **Maven** for dependency management

## 📋 Prerequisites

### Frontend

- Node.js 18+ and npm
- Modern web browser with Web Audio API support

### Backend

- Java 17 or higher
- Maven 3.6+
- Google Cloud Account with Vertex AI enabled
- Google Cloud credentials (JSON key file)

## 🛠️ Setup Instructions

### 1. Frontend Setup

```bash
cd frontend
npm install
npm run dev
```

The frontend will start on `http://localhost:3000`

### 2. Backend Setup

#### Configure Google Cloud Credentials

1. Create a Google Cloud Project
2. Enable Vertex AI API
3. Create a service account and download the JSON key
4. Set environment variables:

**Windows (PowerShell):**

```powershell
$env:GOOGLE_APPLICATION_CREDENTIALS="C:\path\to\your\credentials.json"
$env:GEMINI_PROJECT_ID="your-project-id"
$env:GEMINI_LOCATION="us-central1"
```

**Linux/Mac:**

```bash
export GOOGLE_APPLICATION_CREDENTIALS="/path/to/your/credentials.json"
export GEMINI_PROJECT_ID="your-project-id"
export GEMINI_LOCATION="us-central1"
```

#### Run the Backend

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

The backend will start on `http://localhost:8080`

## 🎯 Usage

1. Open your browser and navigate to `http://localhost:3000`
2. Click **"Start Recording"** to begin
3. Grant microphone permissions when prompted
4. Speak into your microphone
5. Watch the circular visualizer respond to your voice
6. See real-time transcriptions appear below the visualizer
7. Click **"Stop Recording"** when finished

## 🔧 Configuration

### Frontend Configuration

Edit `frontend/src/components/AudioVisualizer.tsx`:

- WebSocket URL: Line 116 - `ws://localhost:8080/stream-audio`
- Audio chunk interval: Line 154 - `mediaRecorder.start(500)` (500ms)
- Visualizer settings: Lines 40-42 (FFT size, smoothing)

### Backend Configuration

Edit `backend/src/main/resources/application.properties`:

- Server port: `server.port=8080`
- Gemini model: `gemini.model=gemini-1.5-pro`
- Buffer thresholds in `GeminiService.java`:
  - Size threshold: `BUFFER_SIZE_THRESHOLD = 256 * 1024` (256KB)
  - Time threshold: `TIME_THRESHOLD_MS = 2000` (2 seconds)

## 📊 Performance Optimization

### Frontend

- Canvas rendering at 60FPS using `requestAnimationFrame`
- Efficient memory management with proper cleanup
- Audio chunks sent every 500ms to balance latency and bandwidth
- MediaRecorder with optimal codec selection (WebM/Opus)

### Backend

- Reactive streams (Flux/Mono) for non-blocking I/O
- Buffering strategy to optimize API calls
- Concurrent session management with ConcurrentHashMap
- Scheduled on boundedElastic for CPU-intensive operations

## 🐛 Troubleshooting

### Microphone Access Issues

- Ensure HTTPS or localhost is being used
- Check browser permissions
- Verify no other application is using the microphone

### WebSocket Connection Errors

- Verify backend is running on port 8080
- Check CORS configuration
- Ensure firewall allows WebSocket connections

### Transcription Not Working

- Verify Google Cloud credentials are set correctly
- Check Vertex AI API is enabled
- Review backend logs for errors
- Ensure sufficient quota in Google Cloud

### Audio Format Issues

- The system automatically detects supported formats
- Prefers: audio/webm;codecs=opus → audio/webm → audio/ogg

## 📝 API Documentation

### WebSocket Endpoint

**URL:** `ws://localhost:8080/stream-audio`

**Protocol:**

- **Client → Server:** Binary messages (audio chunks)
- **Server → Client:** Text messages (transcription results)

**Audio Format:** WebM with Opus codec (preferred)
**Sample Rate:** 44.1 kHz
**Bit Rate:** 128 kbps

## 🏆 Technical Highlights

### Frontend

- ✅ No placeholder comments - Full implementation
- ✅ Proper resource cleanup on unmount
- ✅ Error handling with user-friendly messages
- ✅ Responsive canvas with automatic resizing
- ✅ Connection status indicator
- ✅ Gradient-based visualizer with HSL colors

### Backend

- ✅ Full reactive stack (no blocking operations)
- ✅ Session management with buffering strategy
- ✅ Comprehensive logging for debugging
- ✅ Graceful error handling
- ✅ Automatic resource cleanup
- ✅ CORS configuration for local development

## 📦 Project Structure

```
prepxl/
├── frontend/
│   ├── src/
│   │   ├── components/
│   │   │   └── AudioVisualizer.tsx    # Main visualizer component
│   │   ├── App.tsx                     # Root component
│   │   ├── main.tsx                    # Entry point
│   │   └── index.css                   # Global styles
│   ├── index.html
│   ├── package.json
│   ├── vite.config.ts
│   └── tailwind.config.js
│
└── backend/
    ├── src/main/java/com/prepxl/audiotranscription/
    │   ├── AudioTranscriptionApplication.java
    │   ├── config/
    │   │   ├── CorsConfig.java
    │   │   ├── GeminiProperties.java
    │   │   └── WebSocketConfig.java
    │   ├── handler/
    │   │   └── AudioWebSocketHandler.java
    │   └── service/
    │       └── GeminiService.java
    ├── src/main/resources/
    │   └── application.properties
    └── pom.xml
```

## 🔒 Security Notes

- Never commit Google Cloud credentials to version control
- Use environment variables for sensitive configuration
- Implement authentication for production use
- Consider rate limiting for API calls
- Use HTTPS in production

## 📈 Scaling Considerations

- Use Redis for session storage in multi-instance deployments
- Implement connection pooling for Gemini API
- Consider using a message queue for audio processing
- Add caching layer for repeated transcriptions
- Monitor and adjust buffer thresholds based on usage patterns

## 📄 License

This project is for technical interview demonstration purposes.

## 👨‍💻 Author

Built as a demonstration of full-stack engineering expertise.
