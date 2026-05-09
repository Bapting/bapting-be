package com.bapting.common.websocket;

import com.bapting.domain.chat.dto.ChatMessageResponse;
import com.bapting.domain.chat.service.ChatService;
import com.bapting.domain.matching.service.MatchingService;
import com.bapting.domain.realtime.service.RealtimeService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.Map;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

@Component
public class BaptingWebSocketHandler extends TextWebSocketHandler {

    private final ObjectMapper objectMapper;
    private final WebSocketSessionRegistry sessionRegistry;
    private final MatchingService matchingService;
    private final ChatService chatService;
    private final RealtimeService realtimeService;

    public BaptingWebSocketHandler(
            ObjectMapper objectMapper,
            WebSocketSessionRegistry sessionRegistry,
            MatchingService matchingService,
            ChatService chatService,
            RealtimeService realtimeService
    ) {
        this.objectMapper = objectMapper;
        this.sessionRegistry = sessionRegistry;
        this.matchingService = matchingService;
        this.chatService = chatService;
        this.realtimeService = realtimeService;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        sessionRegistry.register(session);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessionRegistry.remove(session.getId());
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        WsInboundMessage inbound;
        try {
            inbound = objectMapper.readValue(message.getPayload(), WsInboundMessage.class);
        } catch (IOException e) {
            realtimeService.sendError(session.getId(), "Invalid message payload.", null);
            return;
        }

        Long userId = sessionRegistry.getUserId(session.getId());
        if (userId == null) {
            realtimeService.sendError(session.getId(), "Unauthorized websocket session.", inbound.clientMessageId());
            return;
        }

        try {
            routeInbound(session, userId, inbound);
        } catch (Exception ex) {
            realtimeService.sendError(session.getId(), ex.getMessage(), inbound.clientMessageId());
        }
    }

    private void routeInbound(WebSocketSession session, Long userId, WsInboundMessage inbound) {
        if (!StringUtils.hasText(inbound.eventType())) {
            realtimeService.sendError(session.getId(), "eventType is required.", inbound.clientMessageId());
            return;
        }

        switch (inbound.eventType()) {
            case "MATCHING_SUBSCRIBE" -> handleMatchingSubscribe(session, userId, inbound);
            case "CHAT_SUBSCRIBE" -> handleChatSubscribe(session, userId, inbound);
            case "CHAT_SEND" -> handleChatSend(session, userId, inbound);
            case "CHAT_LEAVE" -> handleChatLeave(session, userId, inbound);
            default -> realtimeService.sendError(session.getId(), "Unsupported eventType: " + inbound.eventType(), inbound.clientMessageId());
        }
    }

    private void handleMatchingSubscribe(WebSocketSession session, Long userId, WsInboundMessage inbound) {
        if (inbound.requestId() == null) {
            realtimeService.sendError(session.getId(), "requestId is required.", inbound.clientMessageId());
            return;
        }
        matchingService.subscribe(userId, inbound.requestId(), session.getId());
    }

    private void handleChatSubscribe(WebSocketSession session, Long userId, WsInboundMessage inbound) {
        if (inbound.roomId() == null) {
            realtimeService.sendError(session.getId(), "roomId is required.", inbound.clientMessageId());
            return;
        }

        chatService.assertActiveMember(userId, inbound.roomId());
        realtimeService.subscribeChat(session.getId(), inbound.roomId());
        sessionRegistry.sendToSession(
                session.getId(),
                WsEventEnvelope.of(
                        "CHAT_SYSTEM",
                        null,
                        inbound.roomId(),
                        Map.of("message", "Subscribed to room.", "roomId", inbound.roomId()),
                        inbound.clientMessageId()
                )
        );
    }

    private void handleChatSend(WebSocketSession session, Long userId, WsInboundMessage inbound) {
        if (inbound.roomId() == null) {
            realtimeService.sendError(session.getId(), "roomId is required.", inbound.clientMessageId());
            return;
        }

        JsonNode payload = inbound.payload();
        if (payload == null || !payload.hasNonNull("content")) {
            realtimeService.sendError(session.getId(), "payload.content is required.", inbound.clientMessageId());
            return;
        }

        String content = payload.get("content").asText();
        ChatMessageResponse message = chatService.sendUserMessage(userId, inbound.roomId(), content);
        realtimeService.publishChat(inbound.roomId(), "CHAT_MESSAGE", message);
    }

    private void handleChatLeave(WebSocketSession session, Long userId, WsInboundMessage inbound) {
        if (inbound.roomId() == null) {
            realtimeService.sendError(session.getId(), "roomId is required.", inbound.clientMessageId());
            return;
        }

        ChatMessageResponse systemMessage = chatService.leaveRoom(userId, inbound.roomId());
        realtimeService.publishChat(inbound.roomId(), "CHAT_SYSTEM", systemMessage);
    }
}
