package com.cinehub.backend.dto.reservation;

import com.cinehub.backend.model.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record TicketResponse(
        String bookingReference,
        String ticketCode,
        String movieTitle,
        String theatreName,
        String theatreAddress,
        String auditoriumName,
        LocalDateTime startsAt,
        List<String> seats,
        BigDecimal totalAmount,
        String paymentMethod,
        PaymentStatus paymentStatus,
        String qrValue,
        String qrCodeDataUrl
) {
}
