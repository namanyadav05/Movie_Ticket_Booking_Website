package com.cinehub.backend.dto.movie;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record ShowTimeResponse(
        Long id,
        LocalDateTime startsAt,
        LocalDateTime endsAt,
        LocalDate showDate,
        BigDecimal basePrice,
        String theatreName,
        String theatreCity,
        String theatreArea,
        String auditoriumName,
        Long totalSeats,
        Long bookedSeats
) {
}

