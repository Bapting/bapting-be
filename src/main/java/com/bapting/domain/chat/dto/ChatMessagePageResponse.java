package com.bapting.domain.chat.dto;

import java.util.List;

public record ChatMessagePageResponse(
        List<ChatMessageResponse> items,
        Long nextCursor
) {
}
