package com.cinehub.backend.dto.movie;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ShowTimeRequest(
        @NotNull(message = "Movie id is required")
        Long movieId,
        @NotNull(message = "Auditorium id is required")
        Long auditoriumId,
        @NotNull(message = "Start time is required")
        @Future(message = "Showtime must be in the future")
        LocalDateTime startsAt,
        @NotNull(message = "Base price is required")
        @DecimalMin(value = "100.00", message = "Base price must be at least 100")
        BigDecimal basePrice
) {
}

