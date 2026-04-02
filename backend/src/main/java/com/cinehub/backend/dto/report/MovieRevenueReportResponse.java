package com.cinehub.backend.dto.report;

import java.math.BigDecimal;

public record MovieRevenueReportResponse(
        Long movieId,
        String movieTitle,
        long reservationCount,
        long seatsBooked,
        BigDecimal revenue
) {
}

