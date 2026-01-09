# Testing Guide

## Manual Testing Checklist

### Frontend Testing

#### 1. Initial Load

- [ ] Page loads without errors
- [ ] Visualizer canvas is displayed with correct dimensions
- [ ] "Start Recording" button is visible and enabled
- [ ] No console errors

#### 2. Microphone Permission

- [ ] Click "Start Recording"
- [ ] Browser prompts for microphone permission
- [ ] After granting permission, visualizer starts animating
- [ ] Permission denial shows appropriate error message

#### 3. Audio Visualization

- [ ] Visualizer displays circular pattern
- [ ] Bars radiate from center
- [ ] Animation runs smoothly (60 FPS)
- [ ] Bars respond to audio input
- [ ] Colors change based on frequency
- [ ] No flickering or stuttering

#### 4. WebSocket Connection

- [ ] Connection status indicator turns green
- [ ] "Connected to server" message appears
- [ ] Console shows "WebSocket connected"
- [ ] Backend logs show new session

#### 5. Audio Streaming

- [ ] Console shows "Sent X bytes to server" messages
- [ ] Messages appear every ~500ms
- [ ] Backend logs show received binary messages
- [ ] No connection drops

#### 6. Transcription Display

- [ ] Speak clearly into microphone
- [ ] Wait 2-5 seconds
- [ ] Transcription appears below visualizer
- [ ] Multiple transcriptions stack correctly
- [ ] Text is readable and properly formatted

#### 7. Stop Recording

- [ ] Click "Stop Recording" button
- [ ] Visualizer stops animating
- [ ] WebSocket disconnects
- [ ] Connection status turns gray
- [ ] "Start Recording" button reappears

#### 8. Error Handling

- [ ] Stop backend while recording → shows error
- [ ] Deny microphone permission → shows error message
- [ ] No microphone → shows appropriate error
- [ ] Errors are user-friendly

#### 9. Responsive Design

- [ ] Resize browser window → canvas resizes
- [ ] Mobile viewport → layout adapts
- [ ] All buttons remain clickable
- [ ] Text remains readable

#### 10. Memory Management

- [ ] Start and stop recording 5 times
- [ ] Check browser memory (Task Manager)
- [ ] Memory should not continuously increase
- [ ] No memory leaks visible

### Backend Testing

#### 1. Application Startup

- [ ] Application starts without errors
- [ ] Port 8080 is listening
- [ ] Logs show "Started AudioTranscriptionApplication"
- [ ] WebSocket endpoint is registered

#### 2. WebSocket Connection

- [ ] Frontend connects successfully
- [ ] Backend logs show new session ID
- [ ] Session is added to active sessions map

#### 3. Audio Processing

- [ ] Backend receives binary messages
- [ ] Logs show received byte counts
- [ ] Audio buffer accumulates data
- [ ] Buffer processes at thresholds

#### 4. Gemini Integration

- [ ] Credentials are loaded correctly
- [ ] Vertex AI client initializes
- [ ] API calls succeed
- [ ] Streaming responses are received

#### 5. Transcription Streaming

- [ ] Transcriptions are generated
- [ ] Text is sent back to frontend
- [ ] Logs show transcription content
- [ ] No blocked threads

#### 6. Session Cleanup

- [ ] WebSocket disconnect removes session
- [ ] Resources are released
- [ ] No memory leaks
- [ ] Logs confirm cleanup

#### 7. Error Handling

- [ ] Invalid audio data → logs error, continues
- [ ] Gemini API error → returns error message
- [ ] Network issues → retries or fails gracefully
- [ ] Concurrent sessions work correctly

#### 8. Performance

- [ ] Multiple simultaneous connections work
- [ ] No thread starvation
- [ ] CPU usage is reasonable
- [ ] Memory usage is stable

## Automated Testing Commands

### Frontend Tests

```bash
cd frontend

# Run lint
npm run lint

# Build for production
npm run build

# Check bundle size
npm run build && ls -lh dist/

# Test in different browsers
# Chrome: npm run dev
# Firefox: npm run dev
# Edge: npm run dev
```

### Backend Tests

```bash
cd backend

# Run unit tests
mvn test

# Run with test profile
mvn spring-boot:run -Dspring-boot.run.profiles=test

# Check for dependency vulnerabilities
mvn dependency:tree
mvn versions:display-dependency-updates

# Build and package
mvn clean package
```

## Integration Testing

### Test Scenario 1: Happy Path

1. Start backend
2. Start frontend
3. Click "Start Recording"
4. Speak: "Hello, this is a test"
5. Wait 3 seconds
6. Verify transcription appears
7. Click "Stop Recording"
8. Verify clean shutdown

**Expected Result:** ✅ Transcription matches spoken words

### Test Scenario 2: Long Recording

1. Start recording
2. Speak continuously for 30 seconds
3. Verify multiple transcription chunks appear
4. Stop recording

**Expected Result:** ✅ All speech is transcribed, no data loss

### Test Scenario 3: Network Interruption

1. Start recording
2. Stop backend
3. Verify error message appears
4. Restart backend
5. Click "Start Recording" again
6. Verify connection works

**Expected Result:** ✅ Graceful error handling and recovery

### Test Scenario 4: Concurrent Users

1. Open 3 browser tabs
2. Start recording in all tabs simultaneously
3. Speak in each
4. Verify all get transcriptions
5. Stop all

**Expected Result:** ✅ All sessions work independently

### Test Scenario 5: Audio Quality

Test with different audio inputs:

- [ ] Clear speech
- [ ] Background noise
- [ ] Whispering
- [ ] Loud volume
- [ ] Music playing

**Expected Result:** ✅ Transcription quality matches audio quality

## Performance Testing

### Load Testing

```bash
# Install wscat for WebSocket testing
npm install -g wscat

# Test WebSocket connection
wscat -c ws://localhost:8080/stream-audio

# Simulate audio chunks
# (Send binary data manually)
```

### Metrics to Monitor

#### Frontend

- **FPS**: Should maintain 60 FPS

  - Open DevTools → Performance → Record
  - Check framerate during recording

- **Memory**: Should be stable

  - DevTools → Memory → Take snapshot
  - Record → Stop → Compare snapshots

- **Network**:
  - DevTools → Network → WS
  - Check message frequency (~2 messages/sec)
  - Check payload sizes

#### Backend

- **CPU Usage**: Should be < 50% per session

  - Windows: Task Manager
  - Linux: `top` or `htop`

- **Memory**: Should be stable

  - Check JVM heap usage
  - Look for memory leaks

- **Response Time**:
  - Check logs for processing times
  - Should be < 5 seconds per transcription

## Debugging Tips

### Frontend Debugging

```javascript
// Add to AudioVisualizer.tsx for debugging

// Log audio levels
console.log("Audio level:", Math.max(...dataArray));

// Log WebSocket state
console.log("WebSocket state:", websocketRef.current?.readyState);

// Log buffer info
console.log("MediaRecorder state:", mediaRecorderRef.current?.state);
```

### Backend Debugging

```java
// Add to GeminiService for debugging

log.debug("Buffer size: {}, Time since last: {}",
    audioBuffer.size(),
    System.currentTimeMillis() - lastProcessTime.get());

log.debug("Active sessions: {}", activeSessions.size());

log.debug("Gemini response chunk: {}", chunk);
```

### Common Issues and Solutions

#### Issue: No audio visualization

**Solution:** Check `analyser.fftSize` and ensure audio is being captured

#### Issue: WebSocket connection fails

**Solution:** Verify backend is running on port 8080, check CORS config

#### Issue: Transcription is empty

**Solution:** Check Gemini API credentials, verify audio format is supported

#### Issue: High CPU usage

**Solution:** Increase buffer thresholds, reduce FFT size

#### Issue: Memory leak

**Solution:** Ensure all resources are cleaned up in useEffect cleanup

## Test Data

### Sample Phrases for Testing

- "The quick brown fox jumps over the lazy dog"
- "Testing one two three"
- "This is a real-time audio transcription system"
- "Hello world, this is a test of the audio capture"
- "Numbers: one, two, three, four, five"

### Expected Behaviors

- **Clear speech**: 95%+ accuracy
- **Background noise**: 80%+ accuracy
- **Whisper**: 60%+ accuracy
- **Loud/distorted**: May have reduced accuracy

## Browser Compatibility

### Tested Browsers

- ✅ Chrome 120+ (Recommended)
- ✅ Edge 120+
- ✅ Firefox 120+
- ⚠️ Safari 17+ (WebM support limited)
- ❌ IE 11 (Not supported)

### Required Features

- Web Audio API
- MediaRecorder API
- WebSocket API
- Canvas API
- ES2020 JavaScript

## CI/CD Testing (Future)

### GitHub Actions Workflow

```yaml
# .github/workflows/test.yml

name: Test

on: [push, pull_request]

jobs:
  frontend:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - uses: actions/setup-node@v3
      - run: cd frontend && npm ci
      - run: cd frontend && npm run lint
      - run: cd frontend && npm run build

  backend:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - uses: actions/setup-java@v3
        with:
          java-version: "17"
      - run: cd backend && mvn test
      - run: cd backend && mvn package
```

## Security Testing

### Checklist

- [ ] No credentials in source code
- [ ] Environment variables used correctly
- [ ] CORS configured appropriately
- [ ] Input validation present
- [ ] Error messages don't leak sensitive info
- [ ] Dependencies have no known vulnerabilities

### Tools

```bash
# Frontend security audit
cd frontend
npm audit

# Backend security check
cd backend
mvn dependency-check:check
```

## Documentation Testing

### Verify Documentation

- [ ] README.md is accurate
- [ ] QUICKSTART.md works step-by-step
- [ ] Code comments are helpful
- [ ] API documentation is complete
- [ ] Architecture diagram matches code
