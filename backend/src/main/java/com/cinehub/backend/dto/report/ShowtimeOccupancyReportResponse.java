package com.cinehub.backend.dto.report;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ShowtimeOccupancyReportResponse(
        Long showTimeId,
        String movieTitle,
        String theatreName,
        String auditoriumName,
        LocalDateTime startsAt,
        long totalSeats,
        long bookedSeats,
        double occupancyRate,
        BigDecimal revenue
) {
}

