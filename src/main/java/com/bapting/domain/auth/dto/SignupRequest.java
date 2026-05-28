package com.bapting.domain.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SignupRequest(
        @NotBlank @Size(min = 4, max = 30) String studentId,
        @NotBlank @Size(min = 8, max = 64) String password
) {
}
