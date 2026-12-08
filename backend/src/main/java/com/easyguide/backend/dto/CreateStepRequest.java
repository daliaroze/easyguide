package com.easyguide.backend.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateStepRequest(
        @NotBlank(message = "Step title is required")
        String title,
        String description
) {
}