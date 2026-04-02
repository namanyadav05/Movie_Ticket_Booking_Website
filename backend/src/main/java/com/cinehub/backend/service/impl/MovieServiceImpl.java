package com.cinehub.backend.service.impl;

import com.cinehub.backend.dto.movie.MovieCardResponse;
import com.cinehub.backend.dto.movie.MovieDetailsResponse;
import com.cinehub.backend.dto.movie.MovieRequest;
import com.cinehub.backend.dto.movie.ShowTimeResponse;
import com.cinehub.backend.exception.ConflictException;
import com.cinehub.backend.exception.ResourceNotFoundException;
import com.cinehub.backend.model.Movie;
import com.cinehub.backend.model.ShowTime;
import com.cinehub.backend.model.enums.MovieGenre;
import com.cinehub.backend.model.enums.SeatAvailabilityStatus;
import com.cinehub.backend.repository.MovieRepository;
import com.cinehub.backend.repository.ShowSeatRepository;
import com.cinehub.backend.repository.ShowTimeRepository;
import com.cinehub.backend.service.MovieService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MovieServiceImpl implements MovieService {

    private final MovieRepository movieRepository;
    private final ShowTimeRepository showTimeRepository;
    private final ShowSeatRepository showSeatRepository;

    @Override
    @Transactional(readOnly = true)
    public List<MovieCardResponse> getCatalog(LocalDate showDate, String city, MovieGenre genre, String search, String sortBy) {
        LocalDate targetDate = showDate == null ? LocalDate.now() : showDate;
        String normalizedCity = normalize(city);
        String normalizedSearch = normalize(search);

        List<ShowTime> shows = showTimeRepository.findCatalogShows(targetDate, normalizedCity, null);
        Map<Long, Movie> movieById = new LinkedHashMap<>();
        Map<Long, List<ShowTime>> showsByMovie = new LinkedHashMap<>();

        for (ShowTime showTime : shows) {
            Movie movie = showTime.getMovie();
            if (!movie.isActive()) {
                continue;
            }
            if (genre != null && !movie.getGenres().contains(genre)) {
                continue;
            }
            if (normalizedSearch != null && !containsSearch(movie, normalizedSearch)) {
                continue;
            }
            movieById.put(movie.getId(), movie);
            showsByMovie.computeIfAbsent(movie.getId(), key -> new ArrayList<>()).add(showTime);
        }

        Comparator<Map.Entry<Long, List<ShowTime>>> comparator = buildCatalogComparator(movieById, sortBy);

        return showsByMovie.entrySet().stream()
                .sorted(comparator)
                .map(entry -> toMovieCardResponse(movieById.get(entry.getKey()), entry.getValue()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MovieDetailsResponse getMovieDetails(Long movieId, LocalDate showDate, String city) {
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found"));

        LocalDate targetDate = showDate == null ? LocalDate.now() : showDate;
        List<ShowTimeResponse> showTimes = showTimeRepository.findCatalogShows(targetDate, normalize(city), movieId).stream()
                .map(this::toShowTimeResponse)
                .toList();

        return new MovieDetailsResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getDescription(),
                movie.getPosterUrl(),
                movie.getTrailerUrl(),
                movie.getLanguage(),
                movie.getCertificateRating(),
                movie.getDurationMinutes(),
                movie.getReleaseDate(),
                movie.getGenres().stream().toList(),
                showTimes
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovieCardResponse> getAdminMovies() {
        return movieRepository.findAll(Sort.by(Sort.Direction.ASC, "title")).stream()
                .map(movie -> toMovieCardResponse(movie, showTimeRepository.findByMovieIdOrderByStartsAtAsc(movie.getId())))
                .toList();
    }

    @Override
    @Transactional
    public MovieCardResponse createMovie(MovieRequest request) {
        Movie movie = Movie.builder()
                .title(request.title().trim())
                .description(request.description().trim())
                .posterUrl(request.posterUrl().trim())
                .trailerUrl(blankToNull(request.trailerUrl()))
                .durationMinutes(request.durationMinutes())
                .language(request.language().trim())
                .certificateRating(request.certificateRating().trim())
                .releaseDate(request.releaseDate())
                .genres(request.genres())
                .active(request.active())
                .build();

        Movie savedMovie = movieRepository.save(movie);
        return toMovieCardResponse(savedMovie, List.of());
    }

    @Override
    @Transactional
    public MovieCardResponse updateMovie(Long movieId, MovieRequest request) {
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found"));

        movie.setTitle(request.title().trim());
        movie.setDescription(request.description().trim());
        movie.setPosterUrl(request.posterUrl().trim());
        movie.setTrailerUrl(blankToNull(request.trailerUrl()));
        movie.setDurationMinutes(request.durationMinutes());
        movie.setLanguage(request.language().trim());
        movie.setCertificateRating(request.certificateRating().trim());
        movie.setReleaseDate(request.releaseDate());
        movie.setGenres(request.genres());
        movie.setActive(request.active());

        Movie savedMovie = movieRepository.save(movie);
        return toMovieCardResponse(savedMovie, showTimeRepository.findByMovieIdOrderByStartsAtAsc(movieId));
    }

    @Override
    @Transactional
    public void deleteMovie(Long movieId) {
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found"));

        if (!showTimeRepository.findByMovieIdOrderByStartsAtAsc(movieId).isEmpty()) {
            throw new ConflictException("Delete or cancel the movie's showtimes before deleting the movie");
        }

        movieRepository.delete(movie);
    }

    private MovieCardResponse toMovieCardResponse(Movie movie, List<ShowTime> showTimes) {
        return new MovieCardResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getDescription(),
                movie.getPosterUrl(),
                movie.getLanguage(),
                movie.getCertificateRating(),
                movie.getDurationMinutes(),
                movie.getReleaseDate(),
                movie.getGenres().stream().toList(),
                showTimes.stream().map(this::toShowTimeResponse).toList()
        );
    }

    private ShowTimeResponse toShowTimeResponse(ShowTime showTime) {
        long totalSeats = (long) showTime.getAuditorium().getRowsCount() * showTime.getAuditorium().getSeatsPerRow();
        long bookedSeats = showSeatRepository.countByShowTimeIdAndStatus(showTime.getId(), SeatAvailabilityStatus.BOOKED);

        return new ShowTimeResponse(
                showTime.getId(),
                showTime.getStartsAt(),
                showTime.getEndsAt(),
                showTime.getShowDate(),
                showTime.getBasePrice(),
                showTime.getAuditorium().getTheatre().getName(),
                showTime.getAuditorium().getTheatre().getCity(),
                showTime.getAuditorium().getTheatre().getArea(),
                showTime.getAuditorium().getName(),
                totalSeats,
                bookedSeats
        );
    }

    private Comparator<Map.Entry<Long, List<ShowTime>>> buildCatalogComparator(Map<Long, Movie> movieById, String sortBy) {
        String normalizedSort = normalize(sortBy);
        if (Objects.equals(normalizedSort, "title")) {
            return Comparator.comparing(entry -> movieById.get(entry.getKey()).getTitle(), String.CASE_INSENSITIVE_ORDER);
        }
        if (Objects.equals(normalizedSort, "release")) {
            return Comparator.<Map.Entry<Long, List<ShowTime>>, LocalDate>comparing(
                            entry -> movieById.get(entry.getKey()).getReleaseDate())
                    .reversed();
        }
        if (Objects.equals(normalizedSort, "duration")) {
            return Comparator.comparingInt(entry -> movieById.get(entry.getKey()).getDurationMinutes());
        }
        return Comparator.comparing(entry -> entry.getValue().stream()
                .map(ShowTime::getStartsAt)
                .sorted()
                .findFirst()
                .orElseThrow());
    }

    private boolean containsSearch(Movie movie, String search) {
        return movie.getTitle().toLowerCase(Locale.ROOT).contains(search)
                || movie.getDescription().toLowerCase(Locale.ROOT).contains(search)
                || movie.getGenres().stream()
                .map(Enum::name)
                .collect(Collectors.joining(" "))
                .toLowerCase(Locale.ROOT)
                .contains(search);
    }

    private String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim().toLowerCase(Locale.ROOT);
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}

