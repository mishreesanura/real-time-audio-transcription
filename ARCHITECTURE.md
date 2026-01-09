# System Architecture

## High-Level Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                         CLIENT BROWSER                           │
│                                                                   │
│  ┌────────────────────────────────────────────────────────┐    │
│  │              React Application (Port 3000)              │    │
│  │                                                          │    │
│  │  ┌─────────────────────────────────────────────────┐  │    │
│  │  │         AudioVisualizer Component                │  │    │
│  │  │                                                   │  │    │
│  │  │  • getUserMedia() → Microphone Access           │  │    │
│  │  │  • AudioContext → Audio Processing              │  │    │
│  │  │  • AnalyserNode → Frequency Analysis (FFT)      │  │    │
│  │  │  • Canvas → 60FPS Circular Visualizer           │  │    │
│  │  │  • MediaRecorder → Audio Encoding (WebM/Opus)   │  │    │
│  │  │  • WebSocket Client → Bidirectional Stream      │  │    │
│  │  └─────────────────────────────────────────────────┘  │    │
│  └────────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────────┘
                            │
                            │ WebSocket Connection
                            │ ws://localhost:8080/stream-audio
                            │
                            ▼
┌─────────────────────────────────────────────────────────────────┐
│                   SPRING BOOT BACKEND (Port 8080)                │
│                                                                   │
│  ┌────────────────────────────────────────────────────────┐    │
│  │            WebFlux WebSocket Handler                    │    │
│  │                                                          │    │
│  │  AudioWebSocketHandler                                  │    │
│  │  • handle() → Session Management                       │    │
│  │  • receive() → Binary Audio Chunks                     │    │
│  │  • send() → Text Transcriptions                        │    │
│  └────────────────────────────────────────────────────────┘    │
│                            │                                     │
│                            ▼                                     │
│  ┌────────────────────────────────────────────────────────┐    │
│  │                 GeminiService                           │    │
│  │                                                          │    │
│  │  • createSession() → Initialize Audio Session          │    │
│  │  • processAudioChunk() → Buffer Management             │    │
│  │  • transcribeAudio() → Gemini API Call                 │    │
│  │                                                          │    │
│  │  AudioSession (per WebSocket connection)               │    │
│  │  • ByteArrayOutputStream → Audio Buffer                │    │
│  │  • Sinks.Many<String> → Transcription Stream           │    │
│  │  • Buffering Strategy:                                  │    │
│  │    - Size: 256 KB threshold                             │    │
│  │    - Time: 2 second threshold                           │    │
│  └────────────────────────────────────────────────────────┘    │
│                            │                                     │
│                            ▼                                     │
│  ┌────────────────────────────────────────────────────────┐    │
│  │            Reactive Streams (Flux/Mono)                 │    │
│  │                                                          │    │
│  │  • Flux.fromCallable() → Async Processing              │    │
│  │  • subscribeOn(boundedElastic) → Thread Pool           │    │
│  │  • Sinks.many().multicast() → Multi-subscriber         │    │
│  └────────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────────┘
                            │
                            │ HTTPS API Calls
                            │
                            ▼
┌─────────────────────────────────────────────────────────────────┐
│              GOOGLE CLOUD VERTEX AI (Gemini API)                │
│                                                                   │
│  ┌────────────────────────────────────────────────────────┐    │
│  │              Generative Model (Gemini)                  │    │
│  │                                                          │    │
│  │  • generateContentStream()                              │    │
│  │  • Input: Audio Binary + Text Prompt                    │    │
│  │  • Output: Streaming Text Transcription                 │    │
│  │  • Model: gemini-1.5-pro                                │    │
│  └────────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────────┘
```

## Data Flow Diagram

```
USER SPEAKS
    │
    ▼
[Microphone] ──► getUserMedia()
    │
    ▼
[MediaStream] ──► AudioContext + AnalyserNode ──► Canvas Visualizer (60 FPS)
    │
    ▼
[MediaRecorder] ──► Encode to WebM/Opus
    │
    │ (Every 500ms)
    ▼
[WebSocket Client] ──SEND BINARY──► [WebSocket Server]
                                            │
                                            ▼
                                    [AudioWebSocketHandler]
                                            │
                                            ▼
                                    [GeminiService]
                                            │
                                            ▼
                                    [Audio Buffer] (256KB or 2s)
                                            │
                                            ▼
                                    [Gemini API Call]
                                            │
                                            ▼
                                    [Streaming Response]
                                            │
                                            ▼
                                    [Flux<String>]
                                            │
                                            ▼
[WebSocket Client] ◄──SEND TEXT──── [WebSocket Server]
    │
    ▼
[Display Transcription]
```

## Component Interaction

### Frontend Flow

1. **User clicks "Start Recording"**

   - Request microphone permission
   - Initialize AudioContext and AnalyserNode
   - Create MediaRecorder
   - Open WebSocket connection

2. **Audio Processing Loop**

   - MediaStream → AudioContext → AnalyserNode
   - AnalyserNode.getByteFrequencyData() → frequency data
   - requestAnimationFrame() → draw on canvas (60 FPS)

3. **Audio Streaming Loop**

   - MediaRecorder captures audio chunks (500ms intervals)
   - ondataavailable → Convert Blob to ArrayBuffer
   - WebSocket.send(ArrayBuffer) → Send to backend

4. **Transcription Reception**

   - WebSocket.onmessage → Receive text from server
   - Update React state → Display in UI

5. **User clicks "Stop Recording"**
   - Stop MediaRecorder
   - Close WebSocket
   - Cancel animation frame
   - Stop all MediaStream tracks
   - Close AudioContext

### Backend Flow

1. **WebSocket Connection Established**

   - Generate unique session ID
   - Create AudioSession with:
     - ByteArrayOutputStream for buffering
     - Sinks.Many<String> for transcription stream
   - Return Flux<String> to handler

2. **Binary Message Received**

   - Extract ByteBuffer from WebSocket message
   - Add to AudioSession buffer
   - Check buffer thresholds:
     - Size >= 256 KB OR
     - Time since last process >= 2 seconds

3. **Process Buffer**

   - Extract buffered audio bytes
   - Call Gemini API asynchronously:
     - Create multimodal content (audio + prompt)
     - generateContentStream()
     - Collect streaming response
   - Emit transcription to Flux

4. **Transcription Emitted**

   - Sinks.Many.tryEmitNext(text)
   - Flux delivers to WebSocket handler
   - Handler converts to WebSocket text message
   - Send to client

5. **WebSocket Connection Closed**
   - Close session in GeminiService
   - Complete Flux stream
   - Clean up resources

## Technology Stack Details

### Frontend Technologies

- **React 18.2**: Component-based UI
- **TypeScript 5.2**: Type-safe development
- **Vite 5.0**: Fast build tool and dev server
- **Tailwind CSS 3.3**: Utility-first styling
- **Web Audio API**: Native browser audio processing
- **MediaRecorder API**: Audio capture and encoding
- **WebSocket API**: Real-time bidirectional communication
- **Canvas API**: High-performance 2D rendering

### Backend Technologies

- **Spring Boot 3.2**: Framework foundation
- **Spring WebFlux**: Reactive web framework
- **Spring WebSocket**: WebSocket support
- **Project Reactor**: Reactive streams (Flux/Mono)
- **Google Vertex AI SDK 1.0**: Gemini integration
- **Jackson**: JSON serialization
- **SLF4J + Logback**: Logging
- **Maven**: Build and dependency management

## Performance Characteristics

### Frontend Performance

- **Rendering**: 60 FPS canvas animation
- **Audio Capture**: 44.1 kHz, 128 kbps
- **Chunk Size**: ~64 KB per 500ms chunk
- **Network**: ~10-15 KB/s upload rate
- **Memory**: ~50-100 MB typical usage

### Backend Performance

- **Concurrency**: Non-blocking reactive streams
- **Threading**: Bounded elastic scheduler for CPU work
- **Memory**: O(n) per active session
- **Buffering**: 256 KB max per session
- **Latency**:
  - Network: <100ms (local)
  - Processing: 2-5s (Gemini API)
  - Total: ~2-5 seconds end-to-end

## Security Considerations

### Frontend

- ✅ HTTPS required for microphone access (production)
- ✅ Localhost exception for development
- ✅ User must explicitly grant microphone permission
- ✅ WebSocket over secure connection (WSS in production)

### Backend

- ✅ CORS configured for localhost:3000
- ✅ Service account authentication for Google Cloud
- ⚠️ Add authentication/authorization for production
- ⚠️ Implement rate limiting for production
- ⚠️ Add input validation and sanitization

### Google Cloud

- ✅ Service account with minimal permissions
- ✅ Credentials stored outside repository
- ✅ Environment variable configuration
- ⚠️ Monitor API quota and billing
- ⚠️ Implement cost controls

## Scalability Considerations

### Current Architecture

- Single-instance deployment
- In-memory session storage
- Direct Gemini API calls

### Production Scaling

1. **Horizontal Scaling**

   - Use Redis for session storage
   - Sticky sessions or session replication
   - Load balancer with WebSocket support

2. **Performance Optimization**

   - Connection pooling for Gemini API
   - Caching layer for repeated audio
   - CDN for static frontend assets

3. **Reliability**

   - Circuit breaker for Gemini API
   - Retry logic with exponential backoff
   - Health checks and monitoring

4. **Monitoring**
   - Metrics: latency, throughput, error rate
   - Logging: centralized log aggregation
   - Alerting: API quota, error thresholds
