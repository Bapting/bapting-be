package com.bapting.common.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

@Component
public class WebSocketSessionRegistry {

    private final ObjectMapper objectMapper;

    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
    private final Map<String, Long> sessionUsers = new ConcurrentHashMap<>();
    private final Map<Long, Set<String>> requestSubscribers = new ConcurrentHashMap<>();
    private final Map<Long, Set<String>> roomSubscribers = new ConcurrentHashMap<>();
    private final Map<Long, Set<String>> userSessions = new ConcurrentHashMap<>();

    public WebSocketSessionRegistry(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void register(WebSocketSession session) {
        sessions.put(session.getId(), session);
        Object userId = session.getAttributes().get("userId");
        if (userId instanceof Long id) {
            sessionUsers.put(session.getId(), id);
            userSessions.computeIfAbsent(id, key -> ConcurrentHashMap.newKeySet()).add(session.getId());
        }
    }

    public void remove(String sessionId) {
        Long userId = sessionUsers.remove(sessionId);
        sessions.remove(sessionId);

        requestSubscribers.values().forEach(ids -> ids.remove(sessionId));
        roomSubscribers.values().forEach(ids -> ids.remove(sessionId));

        if (userId != null) {
            Set<String> ids = userSessions.get(userId);
            if (ids != null) {
                ids.remove(sessionId);
                if (ids.isEmpty()) {
                    userSessions.remove(userId);
                }
            }
        }
    }

    public Long getUserId(String sessionId) {
        return sessionUsers.get(sessionId);
    }

    public void subscribeMatching(String sessionId, Long requestId) {
        requestSubscribers.computeIfAbsent(requestId, key -> ConcurrentHashMap.newKeySet()).add(sessionId);
    }

    public void subscribeChat(String sessionId, Long roomId) {
        roomSubscribers.computeIfAbsent(roomId, key -> ConcurrentHashMap.newKeySet()).add(sessionId);
    }

    public void sendToMatching(Long requestId, WsEventEnvelope envelope) {
        Set<String> sessionIds = requestSubscribers.get(requestId);
        if (sessionIds == null) {
            return;
        }
        sessionIds.forEach(sessionId -> sendToSession(sessionId, envelope));
    }

    public void sendToChat(Long roomId, WsEventEnvelope envelope) {
        Set<String> sessionIds = roomSubscribers.get(roomId);
        if (sessionIds == null) {
            return;
        }
        sessionIds.forEach(sessionId -> sendToSession(sessionId, envelope));
    }

    public void sendToUser(Long userId, WsEventEnvelope envelope) {
        Set<String> sessionIds = userSessions.get(userId);
        if (sessionIds == null) {
            return;
        }
        sessionIds.forEach(sessionId -> sendToSession(sessionId, envelope));
    }

    public void sendToSession(String sessionId, WsEventEnvelope envelope) {
        WebSocketSession session = sessions.get(sessionId);
        if (session == null || !session.isOpen()) {
            remove(sessionId);
            return;
        }

        try {
            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(envelope)));
        } catch (IOException ex) {
            remove(sessionId);
        }
    }
}
