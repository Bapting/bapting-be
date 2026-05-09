package com.bapting.domain.chat.dto;

import com.bapting.domain.chat.entity.ChatMessageType;
import java.time.LocalDateTime;

public record ChatMessageResponse(
        Long id,
        Long senderUserId,
        ChatMessageType type,
        String content,
        LocalDateTime createdAt
) {
}
