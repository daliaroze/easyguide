package com.easyguide.backend.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateStepRequest(
        @NotBlank(message = "Step title is required")
        String title,
        String description
) {
}