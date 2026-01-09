package com.prepxl.audiotranscription.handler;

import com.prepxl.audiotranscription.service.GeminiService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.socket.WebSocketHandler;
import org.springframework.web.reactive.socket.WebSocketMessage;
import org.springframework.web.reactive.socket.WebSocketSession;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.nio.ByteBuffer;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class AudioWebSocketHandler implements WebSocketHandler {

  private final GeminiService geminiService;

  @Override
  public Mono<Void> handle(WebSocketSession session) {
    String sessionId = UUID.randomUUID().toString();
    log.info("New WebSocket connection established. Session ID: {}, Remote: {}",
        sessionId, session.getHandshakeInfo().getRemoteAddress());

    Flux<String> transcriptionFlux = geminiService.createSession(sessionId);

    Mono<Void> input = session.receive()
        .doOnNext(message -> {
          if (message.getType() == WebSocketMessage.Type.BINARY) {
            ByteBuffer payload = message.getPayload().asByteBuffer();
            int size = payload.remaining();
            log.debug("Session {}: Received binary message of {} bytes", sessionId, size);

            geminiService.processAudioChunk(sessionId, payload);
          } else if (message.getType() == WebSocketMessage.Type.TEXT) {
            String textMessage = message.getPayloadAsText();
            log.debug("Session {}: Received text message: {}", sessionId, textMessage);

            if ("ping".equalsIgnoreCase(textMessage)) {
              log.debug("Session {}: Received ping", sessionId);
            }
          }
        })
        .doOnError(error -> {
          log.error("Session {}: Error receiving message: {}", sessionId, error.getMessage(), error);
        })
        .doOnComplete(() -> {
          log.info("Session {}: Input stream completed", sessionId);
          geminiService.closeSession(sessionId);
        })
        .then();

    Mono<Void> output = session.send(
        transcriptionFlux
            .map(text -> {
              log.debug("Session {}: Sending transcription: {}", sessionId, text);
              return session.textMessage(text);
            })
            .doOnNext(msg -> log.trace("Session {}: Message sent to client", sessionId))
            .doOnError(error -> log.error("Session {}: Error sending message: {}",
                sessionId, error.getMessage()))
            .doOnComplete(() -> log.info("Session {}: Output stream completed", sessionId)));

    return Mono.zip(input, output)
        .doOnError(error -> {
          log.error("Session {}: WebSocket error: {}", sessionId, error.getMessage(), error);
          geminiService.closeSession(sessionId);
        })
        .doFinally(signalType -> {
          log.info("Session {}: WebSocket connection closed with signal: {}",
              sessionId, signalType);
          geminiService.closeSession(sessionId);
        })
        .then();
  }
}
