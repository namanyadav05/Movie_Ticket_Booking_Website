package com.cinehub.backend.dto.reservation;

import com.cinehub.backend.model.enums.PaymentStatus;
import com.cinehub.backend.model.enums.ReservationStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ReservationResponse(
        Long id,
        String bookingReference,
        String ticketCode,
        String movieTitle,
        String posterUrl,
        String theatreName,
        String auditoriumName,
        LocalDateTime startsAt,
        ReservationStatus status,
        PaymentStatus paymentStatus,
        String paymentMethod,
        BigDecimal totalAmount,
        List<String> seats,
        LocalDateTime reservedAt
) {
}

