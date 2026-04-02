package com.cinehub.backend.controller;

import com.cinehub.backend.dto.movie.MovieCardResponse;
import com.cinehub.backend.dto.movie.MovieDetailsResponse;
import com.cinehub.backend.dto.movie.ShowTimeResponse;
import com.cinehub.backend.dto.movie.TheatreResponse;
import com.cinehub.backend.dto.reservation.SeatLayoutResponse;
import com.cinehub.backend.model.enums.MovieGenre;
import com.cinehub.backend.service.MovieService;
import com.cinehub.backend.service.ShowtimeService;
import com.cinehub.backend.service.TheatreService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/public")
@RequiredArgsConstructor
public class PublicCatalogController {

    private final MovieService movieService;
    private final ShowtimeService showtimeService;
    private final TheatreService theatreService;

    @GetMapping("/movies")
    public List<MovieCardResponse> getMovies(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) MovieGenre genre,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String sortBy
    ) {
        return movieService.getCatalog(date, city, genre, search, sortBy);
    }

    @GetMapping("/movies/{movieId}")
    public MovieDetailsResponse getMovieDetails(
            @PathVariable Long movieId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) String city
    ) {
        return movieService.getMovieDetails(movieId, date, city);
    }

    @GetMapping("/movies/{movieId}/showtimes")
    public List<ShowTimeResponse> getMovieShowTimes(
            @PathVariable Long movieId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) String city
    ) {
        return showtimeService.getShowTimes(movieId, date, city);
    }

    @GetMapping("/showtimes/{showTimeId}/seats")
    public SeatLayoutResponse getSeatLayout(@PathVariable Long showTimeId) {
        return showtimeService.getSeatLayout(showTimeId);
    }

    @GetMapping("/theatres")
    public List<TheatreResponse> getTheatres(
            @RequestParam(required = false) BigDecimal latitude,
            @RequestParam(required = false) BigDecimal longitude
    ) {
        return theatreService.getTheatres(latitude, longitude);
    }

    @GetMapping("/cities")
    public List<String> getCities() {
        return theatreService.getCities();
    }
}
