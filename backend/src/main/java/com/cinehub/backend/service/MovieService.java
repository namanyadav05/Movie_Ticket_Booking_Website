package com.cinehub.backend.service;

import com.cinehub.backend.dto.movie.MovieCardResponse;
import com.cinehub.backend.dto.movie.MovieDetailsResponse;
import com.cinehub.backend.dto.movie.MovieRequest;
import com.cinehub.backend.model.enums.MovieGenre;

import java.time.LocalDate;
import java.util.List;

public interface MovieService {

    List<MovieCardResponse> getCatalog(LocalDate showDate, String city, MovieGenre genre, String search, String sortBy);

    MovieDetailsResponse getMovieDetails(Long movieId, LocalDate showDate, String city);

    List<MovieCardResponse> getAdminMovies();

    MovieCardResponse createMovie(MovieRequest request);

    MovieCardResponse updateMovie(Long movieId, MovieRequest request);

    void deleteMovie(Long movieId);
}

