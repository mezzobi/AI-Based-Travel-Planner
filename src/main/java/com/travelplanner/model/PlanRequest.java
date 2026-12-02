package com.travelplanner.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PlanRequest(
        @NotBlank(message = "destination is required")
        @Size(max = 120, message = "destination must be 120 characters or fewer")
        String destination,
        @Min(value = 1, message = "days must be at least 1")
        @Max(value = 14, message = "days cannot exceed 14")
        int days,
        @NotBlank(message = "travel style is required")
        @Size(max = 80, message = "travel style must be 80 characters or fewer")
        String travelStyle,
        @Size(max = 300, message = "interests must be 300 characters or fewer")
        String interests
) {
}
