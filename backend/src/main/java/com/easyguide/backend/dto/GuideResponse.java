package com.easyguide.backend.dto;

import java.time.Instant;

public record GuideResponse(
        Long id,
        String title,
        String description,
        Instant createdAt,
        Instant updatedAt
) {
}