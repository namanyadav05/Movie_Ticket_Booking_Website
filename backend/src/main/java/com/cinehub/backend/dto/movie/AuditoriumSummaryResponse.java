package com.cinehub.backend.dto.movie;

public record AuditoriumSummaryResponse(
        Long id,
        String name,
        Integer rowsCount,
        Integer seatsPerRow
) {
}

