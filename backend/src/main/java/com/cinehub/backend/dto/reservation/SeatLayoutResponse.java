package com.cinehub.backend.dto.reservation;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record SeatLayoutResponse(
        Long showTimeId,
        String movieTitle,
        String theatreName,
        String auditoriumName,
        LocalDateTime startsAt,
        Long totalSeats,
        Long bookedSeats,
        Long availableSeats,
        BigDecimal priceFrom,
        List<SeatRowResponse> rows
) {
}

