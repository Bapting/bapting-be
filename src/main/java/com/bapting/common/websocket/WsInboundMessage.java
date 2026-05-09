package com.bapting.common.websocket;

import com.fasterxml.jackson.databind.JsonNode;

public record WsInboundMessage(
        String eventType,
        Long requestId,
        Long roomId,
        JsonNode payload,
        String clientMessageId
) {
}
