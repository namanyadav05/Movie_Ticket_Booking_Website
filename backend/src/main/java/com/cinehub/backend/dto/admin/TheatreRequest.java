package com.cinehub.backend.dto.admin;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public record TheatreRequest(
        @NotBlank(message = "Theatre name is required")
        String name,
        @NotBlank(message = "City is required")
        String city,
        String area,
        @NotBlank(message = "Address is required")
        String address,
        BigDecimal latitude,
        BigDecimal longitude,
        @NotNull(message = "Auditoriums are required")
        @NotEmpty(message = "Add at least one auditorium")
        @Size(max = 8, message = "A theatre can have at most 8 auditoriums in this demo project")
        List<@Valid AuditoriumRequest> auditoriums
) {
}

