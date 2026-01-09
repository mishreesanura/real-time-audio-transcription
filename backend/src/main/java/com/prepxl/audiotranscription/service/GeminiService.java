package com.prepxl.audiotranscription.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.prepxl.audiotranscription.config.GeminiProperties;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;
import reactor.core.scheduler.Schedulers;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Base64;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Service
public class GeminiService {

  private final GeminiProperties geminiProperties;
  private final ConcurrentHashMap<String, AudioSession> activeSessions;
  private final OkHttpClient httpClient;
  private final ObjectMapper objectMapper;
  private static final String GEMINI_API_URL = "https://generativelanguage.googleapis.com/v1beta/models/";

  public GeminiService(GeminiProperties geminiProperties) {
    this.geminiProperties = geminiProperties;
    this.activeSessions = new ConcurrentHashMap<>();
    this.httpClient = new OkHttpClient.Builder().build();
    this.objectMapper = new ObjectMapper();

    log.info("Initializing Gemini Service with model: {}", geminiProperties.getModel());
    log.info("Gemini Service initialized successfully");
  }

  public Flux<String> createSession(String sessionId) {
    log.info("Creating new session: {}", sessionId);

    AudioSession session = new AudioSession(sessionId);
    activeSessions.put(sessionId, session);

    return session.getTranscriptionFlux()
        .doOnSubscribe(sub -> log.info("Client subscribed to session: {}", sessionId))
        .doOnCancel(() -> {
          log.info("Client cancelled session: {}", sessionId);
          closeSession(sessionId);
        })
        .doOnError(error -> {
          log.error("Error in session {}: {}", sessionId, error.getMessage());
          closeSession(sessionId);
        });
  }

  public void processAudioChunk(String sessionId, ByteBuffer audioData) {
    AudioSession session = activeSessions.get(sessionId);
    if (session == null) {
      log.warn("Session not found: {}", sessionId);
      return;
    }

    session.addAudioChunk(audioData);

    if (session.shouldProcessBuffer()) {
      processBufferedAudio(sessionId, session);
    }
  }

  private void processBufferedAudio(String sessionId, AudioSession session) {
    byte[] audioBuffer = session.getAndResetBuffer();

    if (audioBuffer.length == 0) {
      log.debug("Empty audio buffer for session: {}", sessionId);
      return;
    }

    log.info("Processing {} bytes of audio for session: {}", audioBuffer.length, sessionId);

    reactor.core.publisher.Mono.fromCallable(() -> transcribeAudio(audioBuffer))
        .subscribeOn(Schedulers.boundedElastic())
        .subscribe(
            transcription -> {
              if (transcription != null && !transcription.isEmpty()) {
                log.info("Transcription for session {}: {}", sessionId, transcription);
                session.emitTranscription(transcription);
              }
            },
            error -> {
              log.error("Error transcribing audio for session {}: {}", sessionId, error.getMessage());
              session.emitTranscription("[Transcription Error: " + error.getMessage() + "]");
            });
  }

  private String transcribeAudio(byte[] audioData) {
    try {
      log.debug("Sending audio to Gemini API (size: {} bytes)", audioData.length);

      String base64Audio = Base64.getEncoder().encodeToString(audioData);

      ObjectNode requestBody = objectMapper.createObjectNode();
      ArrayNode contents = requestBody.putArray("contents");
      ObjectNode content = contents.addObject();
      ArrayNode parts = content.putArray("parts");

      ObjectNode textPart = parts.addObject();
      textPart.put("text", "Listen to this audio and transcribe exactly what is said. " +
          "Provide only the transcription without any additional commentary. " +
          "If the audio is unclear or silent, respond with '[unclear]'.");

      ObjectNode audioPart = parts.addObject();
      ObjectNode inlineData = audioPart.putObject("inline_data");
      inlineData.put("mime_type", "audio/webm");
      inlineData.put("data", base64Audio);

      String url = GEMINI_API_URL + geminiProperties.getModel() +
          ":generateContent?key=" + geminiProperties.getApiKey();

      RequestBody body = RequestBody.create(
          requestBody.toString(),
          MediaType.parse("application/json"));

      Request request = new Request.Builder()
          .url(url)
          .post(body)
          .build();

      try (Response response = httpClient.newCall(request).execute()) {
        if (!response.isSuccessful()) {
          String errorBody = response.body() != null ? response.body().string() : "No error body";
          log.error("Gemini API error: {} - {}", response.code(), errorBody);
          return "[Error: API returned " + response.code() + "]";
        }

        String responseBody = response.body().string();
        JsonNode jsonResponse = objectMapper.readTree(responseBody);

        StringBuilder transcription = new StringBuilder();
        JsonNode candidates = jsonResponse.get("candidates");

        if (candidates != null && candidates.isArray() && candidates.size() > 0) {
          JsonNode candidate = candidates.get(0);
          JsonNode contentNode = candidate.get("content");
          if (contentNode != null) {
            JsonNode partsNode = contentNode.get("parts");
            if (partsNode != null && partsNode.isArray()) {
              for (JsonNode part : partsNode) {
                JsonNode text = part.get("text");
                if (text != null) {
                  transcription.append(text.asText());
                }
              }
            }
          }
        }

        String result = transcription.toString().trim();
        log.info("Transcription received: {}", result);
        return result.isEmpty() ? "[No transcription returned]" : result;
      }

    } catch (IOException e) {
      log.error("IOException during transcription: {}", e.getMessage(), e);
      return "[Error: Failed to transcribe audio - " + e.getMessage() + "]";
    } catch (Exception e) {
      log.error("Unexpected error during transcription: {}", e.getMessage(), e);
      return "[Error: " + e.getMessage() + "]";
    }
  }

  public void closeSession(String sessionId) {
    log.info("Closing session: {}", sessionId);
    AudioSession session = activeSessions.remove(sessionId);
    if (session != null) {
      session.complete();
    }
  }

  public void shutdown() {
    log.info("Shutting down Gemini Service");
    activeSessions.keySet().forEach(this::closeSession);
  }

  private static class AudioSession {
    private final String sessionId;
    private final ByteArrayOutputStream audioBuffer;
    private final Sinks.Many<String> transcriptionSink;
    private final AtomicLong lastProcessTime;
    private final AtomicLong totalBytesReceived;

    private static final int BUFFER_SIZE_THRESHOLD = 256 * 1024;
    private static final long TIME_THRESHOLD_MS = 2000;

    public AudioSession(String sessionId) {
      this.sessionId = sessionId;
      this.audioBuffer = new ByteArrayOutputStream();
      this.transcriptionSink = Sinks.many().multicast().onBackpressureBuffer();
      this.lastProcessTime = new AtomicLong(System.currentTimeMillis());
      this.totalBytesReceived = new AtomicLong(0);
    }

    public synchronized void addAudioChunk(ByteBuffer data) {
      byte[] bytes = new byte[data.remaining()];
      data.get(bytes);

      try {
        audioBuffer.write(bytes);
        totalBytesReceived.addAndGet(bytes.length);
        log.debug("Session {}: Added {} bytes to buffer (total: {})",
            sessionId, bytes.length, audioBuffer.size());
      } catch (IOException e) {
        log.error("Failed to write to audio buffer: {}", e.getMessage());
      }
    }

    public synchronized boolean shouldProcessBuffer() {
      int bufferSize = audioBuffer.size();
      long timeSinceLastProcess = System.currentTimeMillis() - lastProcessTime.get();

      boolean shouldProcess = bufferSize >= BUFFER_SIZE_THRESHOLD ||
          (bufferSize > 0 && timeSinceLastProcess >= TIME_THRESHOLD_MS);

      if (shouldProcess) {
        log.debug("Session {}: Buffer should be processed (size: {}, time: {}ms)",
            sessionId, bufferSize, timeSinceLastProcess);
      }

      return shouldProcess;
    }

    public synchronized byte[] getAndResetBuffer() {
      byte[] data = audioBuffer.toByteArray();
      audioBuffer.reset();
      lastProcessTime.set(System.currentTimeMillis());
      log.debug("Session {}: Buffer reset, extracted {} bytes", sessionId, data.length);
      return data;
    }

    public void emitTranscription(String text) {
      log.debug("Session {}: Emitting transcription: {}", sessionId, text);
      transcriptionSink.tryEmitNext(text);
    }

    public Flux<String> getTranscriptionFlux() {
      return transcriptionSink.asFlux();
    }

    public void complete() {
      log.info("Session {}: Completing session (total bytes received: {})",
          sessionId, totalBytesReceived.get());
      transcriptionSink.tryEmitComplete();
    }
  }
}
