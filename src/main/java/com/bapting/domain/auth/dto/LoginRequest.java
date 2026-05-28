package com.bapting.domain.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank @Size(min = 4, max = 30) String studentId,
        @NotBlank String password
) {
}
