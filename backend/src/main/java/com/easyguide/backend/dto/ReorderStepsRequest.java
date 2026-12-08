package com.easyguide.backend.dto;

import jakarta.validation.constraints.NotNull;
import java.util.List;

public record ReorderStepsRequest(
        @NotNull(message = "Step IDs are required")
        List<@NotNull Long> stepIds
) {
}