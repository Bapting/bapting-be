package com.bapting.domain.chat.dto;

import java.time.LocalDateTime;

public record ChatRoomSummaryResponse(
        Long roomId,
        long memberCount,
        String latestMessage,
        LocalDateTime latestMessageAt
) {
}
