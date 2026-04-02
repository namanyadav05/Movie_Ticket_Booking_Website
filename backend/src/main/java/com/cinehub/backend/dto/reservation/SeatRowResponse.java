package com.cinehub.backend.dto.reservation;

import java.util.List;

public record SeatRowResponse(
        String rowLabel,
        List<SeatInfoResponse> seats
) {
}

