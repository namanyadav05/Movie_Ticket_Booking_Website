package com.cinehub.backend.dto.reservation;

import com.cinehub.backend.model.enums.SeatAvailabilityStatus;
import com.cinehub.backend.model.enums.SeatType;

import java.math.BigDecimal;

public record SeatInfoResponse(
        Long showSeatId,
        String seatLabel,
        SeatType seatType,
        SeatAvailabilityStatus status,
        BigDecimal price
) {
}

