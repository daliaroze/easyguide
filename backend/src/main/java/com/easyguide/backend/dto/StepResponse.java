package com.easyguide.backend.dto;

public record StepResponse(
        Long id,
        Long guideId,
        String title,
        String description,
        Integer position
) {
}