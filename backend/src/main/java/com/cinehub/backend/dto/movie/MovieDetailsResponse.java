package com.cinehub.backend.dto.movie;

import com.cinehub.backend.model.enums.MovieGenre;

import java.time.LocalDate;
import java.util.List;

public record MovieDetailsResponse(
        Long id,
        String title,
        String description,
        String posterUrl,
        String trailerUrl,
        String language,
        String certificateRating,
        Integer durationMinutes,
        LocalDate releaseDate,
        List<MovieGenre> genres,
        List<ShowTimeResponse> showTimes
) {
}

