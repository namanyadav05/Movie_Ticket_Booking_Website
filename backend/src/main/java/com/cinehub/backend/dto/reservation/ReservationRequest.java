package com.cinehub.backend.dto.reservation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record ReservationRequest(
        @NotNull(message = "Showtime id is required")
        Long showTimeId,
        @NotEmpty(message = "Select at least one seat")
        List<Long> seatIds,
        @NotBlank(message = "Payment method is required")
        String paymentMethod
) {
}

