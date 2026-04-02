package com.cinehub.backend.dto.admin;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AuditoriumRequest(
        @NotBlank(message = "Auditorium name is required")
        String name,
        @NotNull(message = "Rows count is required")
        @Min(value = 3, message = "Rows count must be at least 3")
        @Max(value = 20, message = "Rows count must be at most 20")
        Integer rowsCount,
        @NotNull(message = "Seats per row is required")
        @Min(value = 4, message = "Seats per row must be at least 4")
        @Max(value = 30, message = "Seats per row must be at most 30")
        Integer seatsPerRow
) {
}

