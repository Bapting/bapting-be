package com.bapting.domain.realtime.service;

import com.bapting.common.websocket.WebSocketSessionRegistry;
import com.bapting.common.websocket.WsEventEnvelope;
import java.time.LocalDateTime;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class RealtimeService {

    private final WebSocketSessionRegistry sessionRegistry;

    public RealtimeService(WebSocketSessionRegistry sessionRegistry) {
        this.sessionRegistry = sessionRegistry;
    }

    public void subscribeMatching(String sessionId, Long requestId) {
        sessionRegistry.subscribeMatching(sessionId, requestId);
    }

    public void subscribeChat(String sessionId, Long roomId) {
        sessionRegistry.subscribeChat(sessionId, roomId);
    }

    public void publishMatching(Long requestId, String eventType, Object payload) {
        sessionRegistry.sendToMatching(requestId, new WsEventEnvelope(eventType, requestId, null, payload, LocalDateTime.now(), null));
    }

    public void publishChat(Long roomId, String eventType, Object payload) {
        sessionRegistry.sendToChat(roomId, new WsEventEnvelope(eventType, null, roomId, payload, LocalDateTime.now(), null));
    }

    public void publishUser(Long userId, String eventType, Object payload) {
        sessionRegistry.sendToUser(userId, new WsEventEnvelope(eventType, null, null, payload, LocalDateTime.now(), null));
    }

    public void sendError(String sessionId, String message, String clientMessageId) {
        sessionRegistry.sendToSession(sessionId, new WsEventEnvelope(
                "ERROR",
                null,
                null,
                Map.of("message", message),
                LocalDateTime.now(),
                clientMessageId
        ));
    }
}
