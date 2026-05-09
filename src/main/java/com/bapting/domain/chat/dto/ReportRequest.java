package com.bapting.domain.chat.dto;

import jakarta.validation.constraints.NotBlank;

public record ReportRequest(
        Long targetUserId,
        @NotBlank String reason,
        String details
) {
}
