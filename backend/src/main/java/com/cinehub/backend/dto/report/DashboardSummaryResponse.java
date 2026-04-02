package com.cinehub.backend.dto.report;

import java.math.BigDecimal;

public record DashboardSummaryResponse(
        long totalReservations,
        long ticketsSold,
        BigDecimal totalRevenue,
        long totalCapacity,
        double occupancyRate,
        long activeMovies,
        long upcomingShows
) {
}

