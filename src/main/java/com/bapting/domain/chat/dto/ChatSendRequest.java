package com.bapting.domain.chat.dto;

import jakarta.validation.constraints.NotBlank;

public record ChatSendRequest(@NotBlank String content) {
}
