package com.cinehub.backend.dto.movie;

import java.math.BigDecimal;
import java.util.List;

public record TheatreResponse(
        Long id,
        String name,
        String city,
        String area,
        String address,
        BigDecimal latitude,
        BigDecimal longitude,
        Double distanceKm,
        List<AuditoriumSummaryResponse> auditoriums
) {
}
