# Project File Structure

```
d:\prepxl\
│
├── 📄 README.md                           # Main project documentation
├── 📄 QUICKSTART.md                       # 5-minute setup guide
├── 📄 ARCHITECTURE.md                     # System architecture details
├── 📄 TESTING.md                          # Testing guide and checklist
├── 📄 PROJECT_SUMMARY.md                  # Project completion summary
├── 📄 GOOGLE_CLOUD_SETUP.md              # Google Cloud configuration guide
├── 📄 .gitignore                          # Git exclusions
├── 📄 .env.example                        # Environment variable template
├── 📄 start.ps1                           # PowerShell startup script
│
├── 📁 frontend/                           # React + TypeScript + Vite frontend
│   ├── 📄 package.json                    # NPM dependencies and scripts
│   ├── 📄 package-lock.json               # (generated after npm install)
│   ├── 📄 vite.config.ts                  # Vite configuration
│   ├── 📄 tsconfig.json                   # TypeScript configuration
│   ├── 📄 tsconfig.node.json              # TypeScript config for Node
│   ├── 📄 tailwind.config.js              # Tailwind CSS configuration
│   ├── 📄 postcss.config.js               # PostCSS configuration
│   ├── 📄 index.html                      # HTML entry point
│   │
│   ├── 📁 src/                            # Source code
│   │   ├── 📄 main.tsx                    # React entry point
│   │   ├── 📄 App.tsx                     # Main App component
│   │   ├── 📄 index.css                   # Global styles (Tailwind imports)
│   │   │
│   │   └── 📁 components/                 # React components
│   │       └── 📄 AudioVisualizer.tsx     # Main visualizer component
│   │                                       # - Microphone access
│   │                                       # - Web Audio API
│   │                                       # - Canvas rendering (60 FPS)
│   │                                       # - MediaRecorder
│   │                                       # - WebSocket client
│   │                                       # - Transcription display
│   │
│   ├── 📁 node_modules/                   # (generated after npm install)
│   ├── 📁 dist/                           # (generated after npm run build)
│   └── 📁 .vite/                          # (Vite cache)
│
└── 📁 backend/                            # Spring Boot + WebFlux backend
    ├── 📄 pom.xml                         # Maven dependencies and build config
    │                                       # - Spring Boot 3.2.1
    │                                       # - Spring WebFlux
    │                                       # - Spring WebSocket
    │                                       # - Google Vertex AI SDK
    │                                       # - Reactor Core
    │
    ├── 📁 src/
    │   ├── 📁 main/
    │   │   ├── 📁 java/
    │   │   │   └── 📁 com/prepxl/audiotranscription/
    │   │   │       │
    │   │   │       ├── 📄 AudioTranscriptionApplication.java
    │   │   │       │   # Spring Boot main class
    │   │   │       │   # Application entry point
    │   │   │       │
    │   │   │       ├── 📁 config/
    │   │   │       │   ├── 📄 GeminiProperties.java
    │   │   │       │   │   # Configuration properties for Gemini
    │   │   │       │   │   # @ConfigurationProperties("gemini")
    │   │   │       │   │
    │   │   │       │   ├── 📄 WebSocketConfig.java
    │   │   │       │   │   # WebSocket endpoint configuration
    │   │   │       │   │   # Maps /stream-audio to handler
    │   │   │       │   │
    │   │   │       │   └── 📄 CorsConfig.java
    │   │   │       │       # CORS configuration
    │   │   │       │       # Allows localhost:3000
    │   │   │       │
    │   │   │       ├── 📁 handler/
    │   │   │       │   └── 📄 AudioWebSocketHandler.java
    │   │   │       │       # WebSocket message handler
    │   │   │       │       # Implements WebSocketHandler
    │   │   │       │       # - handle() method
    │   │   │       │       # - Binary message processing
    │   │   │       │       # - Text message streaming
    │   │   │       │       # - Session management
    │   │   │       │
    │   │   │       └── 📁 service/
    │   │   │           └── 📄 GeminiService.java
    │   │   │               # Gemini API integration
    │   │   │               # - VertexAI client
    │   │   │               # - GenerativeModel
    │   │   │               # - Session management
    │   │   │               # - Audio buffering
    │   │   │               # - Transcription streaming
    │   │   │               # - Reactive Flux/Mono
    │   │   │               # - AudioSession inner class
    │   │   │
    │   │   └── 📁 resources/
    │   │       └── 📄 application.properties
    │   │           # Application configuration
    │   │           # - Server port: 8080
    │   │           # - WebSocket settings
    │   │           # - Gemini configuration
    │   │           # - Logging levels
    │   │
    │   └── 📁 test/
    │       └── 📁 java/
    │           └── (test classes would go here)
    │
    ├── 📁 target/                         # (generated after mvn compile)
    └── 📁 .mvn/                           # (Maven wrapper files)
```

## Key Files Explained

### Frontend Files

#### `package.json`

- Defines NPM dependencies (React, TypeScript, Vite, Tailwind)
- Scripts: `dev`, `build`, `lint`, `preview`
- Specifies versions of all packages

#### `vite.config.ts`

- Vite build tool configuration
- React plugin setup
- Dev server port: 3000

#### `tsconfig.json`

- TypeScript compiler options
- Strict mode enabled
- ES2020 target
- JSX support

#### `tailwind.config.js`

- Tailwind CSS configuration
- Content paths for purging
- Theme customization

#### `src/main.tsx`

- React DOM rendering
- StrictMode wrapper
- Mounts to #root element

#### `src/App.tsx`

- Main application component
- Header with title
- AudioVisualizer integration
- Footer
- Gradient background styling

#### `src/components/AudioVisualizer.tsx` (Core Component)

**Lines 1-10**: Imports and interfaces
**Lines 12-18**: State hooks (recording, transcription, error, connection)
**Lines 20-25**: Refs for audio objects (canvas, context, analyser, etc.)
**Lines 27-91**: `draw()` function - 60FPS circular visualizer
**Lines 93-165**: `startRecording()` - Initialize audio, WebSocket, MediaRecorder
**Lines 167-194**: `stopRecording()` - Cleanup all resources
**Lines 196-222**: useEffect hooks - Canvas resize, cleanup
**Lines 224-340**: JSX render - Canvas, buttons, status, transcription

### Backend Files

#### `pom.xml`

- Maven project configuration
- Parent: Spring Boot 3.2.1
- Dependencies:
  - spring-boot-starter-webflux
  - spring-boot-starter-websocket
  - google-cloud-vertexai
  - reactor-core
  - lombok
- Java 17 compiler configuration

#### `application.properties`

- Server port: 8080
- WebSocket buffer sizes
- Gemini configuration placeholders
- Logging levels

#### `AudioTranscriptionApplication.java`

- `@SpringBootApplication` annotation
- `main()` method
- Entry point for Spring Boot

#### `GeminiProperties.java`

- `@ConfigurationProperties("gemini")`
- Properties: projectId, location, model, apiKey
- Used by GeminiService

#### `WebSocketConfig.java`

- `@Configuration` class
- Bean: `webSocketHandlerMapping()`
- Maps `/stream-audio` → AudioWebSocketHandler
- Bean: `handlerAdapter()` for WebSocket support

#### `CorsConfig.java`

- `@Configuration` + `@EnableWebFlux`
- Implements `WebFluxConfigurer`
- CORS for `http://localhost:3000`
- Methods: GET, POST, PUT, DELETE, OPTIONS

#### `AudioWebSocketHandler.java`

- Implements `WebSocketHandler`
- `handle(WebSocketSession)` method
- Binary message processing → GeminiService
- Text message streaming ← GeminiService
- Session lifecycle management

#### `GeminiService.java`

- `@Service` annotation
- VertexAI client initialization
- GenerativeModel configuration
- Methods:
  - `createSession()` → Returns Flux<String>
  - `processAudioChunk()` → Buffer audio
  - `processBufferedAudio()` → Call Gemini API
  - `transcribeAudio()` → Actual transcription
  - `closeSession()` → Cleanup
- Inner class: `AudioSession`
  - Audio buffer (ByteArrayOutputStream)
  - Transcription sink (Sinks.Many<String>)
  - Buffering thresholds (256KB / 2s)

## File Count Summary

### Frontend

- Configuration files: 8
- Source files: 4
- Total (before build): 12

### Backend

- Configuration files: 2 (pom.xml, application.properties)
- Java source files: 7
- Total: 9

### Documentation

- Markdown files: 7

### Total Project Files

- Source code: 21 files
- Documentation: 7 files
- **Total: 28 files**

## Dependencies Count

### Frontend Dependencies

- **Production**: 2 (react, react-dom)
- **Development**: 13 (TypeScript, Vite, Tailwind, etc.)
- **Total**: 15

### Backend Dependencies

- **Production**: 9 (Spring Boot, WebFlux, Vertex AI, etc.)
- **Development**: 3 (Lombok, Test, etc.)
- **Total**: 12

## Lines of Code Estimate

### Frontend

- TypeScript/TSX: ~500 lines
- Configuration: ~100 lines
- CSS: ~30 lines
- **Total**: ~630 lines

### Backend

- Java: ~700 lines
- Configuration: ~50 lines
- **Total**: ~750 lines

### Documentation

- Markdown: ~2000 lines

### Grand Total

- **Code**: ~1,380 lines
- **Documentation**: ~2,000 lines
- **Overall**: ~3,380 lines

## Build Artifacts (Generated)

### After `npm install` (Frontend)

```
frontend/node_modules/          # ~300 MB
frontend/package-lock.json      # ~500 KB
```

### After `npm run build` (Frontend)

```
frontend/dist/
├── index.html
├── assets/
│   ├── index-[hash].js         # ~150 KB (minified)
│   └── index-[hash].css        # ~10 KB
└── vite.svg
```

### After `mvn compile` (Backend)

```
backend/target/
├── classes/                     # Compiled .class files
├── generated-sources/
└── maven-status/
```

### After `mvn package` (Backend)

```
backend/target/
└── audio-transcription-backend-1.0.0.jar    # ~40 MB (with dependencies)
```

## Important Paths to Remember

### Frontend

- **Dev Server**: http://localhost:3000
- **Source Entry**: `src/main.tsx`
- **Main Component**: `src/components/AudioVisualizer.tsx`
- **Styles**: `src/index.css`

### Backend

- **Server URL**: http://localhost:8080
- **WebSocket**: ws://localhost:8080/stream-audio
- **Main Class**: `com.prepxl.audiotranscription.AudioTranscriptionApplication`
- **Config**: `src/main/resources/application.properties`

### Environment

- **Credentials**: Set via `GOOGLE_APPLICATION_CREDENTIALS`
- **Project ID**: Set via `GEMINI_PROJECT_ID`
- **Location**: Set via `GEMINI_LOCATION`
