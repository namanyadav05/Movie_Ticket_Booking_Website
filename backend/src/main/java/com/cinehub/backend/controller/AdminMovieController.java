package com.cinehub.backend.controller;

import com.cinehub.backend.dto.movie.MovieCardResponse;
import com.cinehub.backend.dto.movie.MovieRequest;
import com.cinehub.backend.service.MovieService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/movies")
@RequiredArgsConstructor
public class AdminMovieController {

    private final MovieService movieService;

    @GetMapping
    public List<MovieCardResponse> getMovies() {
        return movieService.getAdminMovies();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MovieCardResponse createMovie(@Valid @RequestBody MovieRequest request) {
        return movieService.createMovie(request);
    }

    @PutMapping("/{movieId}")
    public MovieCardResponse updateMovie(@PathVariable Long movieId, @Valid @RequestBody MovieRequest request) {
        return movieService.updateMovie(movieId, request);
    }

    @DeleteMapping("/{movieId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMovie(@PathVariable Long movieId) {
        movieService.deleteMovie(movieId);
    }
}

