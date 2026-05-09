package com.bapting.domain.matching.dto;

import com.bapting.domain.matching.entity.MatchMode;
import com.bapting.domain.matching.entity.MatchRequestStatus;
import java.time.LocalDateTime;

public record MatchRequestResponse(
        Long requestId,
        MatchMode mode,
        MatchRequestStatus status,
        LocalDateTime timeSlot,
        LocalDateTime expiresAt,
        boolean relaxationSuggested,
        boolean relaxed,
        Long matchId,
        Long chatRoomId
) {
}
