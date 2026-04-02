package com.cinehub.backend.dto.movie;

import com.cinehub.backend.model.enums.MovieGenre;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.Set;

public record MovieRequest(
        @NotBlank(message = "Title is required")
        String title,
        @NotBlank(message = "Description is required")
        String description,
        @NotBlank(message = "Poster URL is required")
        String posterUrl,
        String trailerUrl,
        @NotNull(message = "Duration is required")
        @Min(value = 30, message = "Duration must be at least 30 minutes")
        Integer durationMinutes,
        @NotBlank(message = "Language is required")
        String language,
        @NotBlank(message = "Certificate rating is required")
        String certificateRating,
        @NotNull(message = "Release date is required")
        LocalDate releaseDate,
        @NotEmpty(message = "Select at least one genre")
        @Size(max = 4, message = "Select at most four genres")
        Set<MovieGenre> genres,
        boolean active
) {
}

