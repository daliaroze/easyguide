package com.easyguide.backend.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateGuideRequest(
        @NotBlank(message = "Guide title is required")
        String title,

        String description
) {
}