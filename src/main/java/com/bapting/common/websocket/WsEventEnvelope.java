package com.bapting.common.websocket;

import java.time.LocalDateTime;

public record WsEventEnvelope(
        String eventType,
        Long requestId,
        Long roomId,
        Object payload,
        LocalDateTime sentAt,
        String clientMessageId
) {
    public static WsEventEnvelope of(String eventType, Long requestId, Long roomId, Object payload, String clientMessageId) {
        return new WsEventEnvelope(eventType, requestId, roomId, payload, LocalDateTime.now(), clientMessageId);
    }
}
