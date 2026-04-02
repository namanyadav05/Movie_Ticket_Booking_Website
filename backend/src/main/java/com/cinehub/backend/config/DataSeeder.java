package com.cinehub.backend.config;

import com.cinehub.backend.model.Auditorium;
import com.cinehub.backend.model.Movie;
import com.cinehub.backend.model.Seat;
import com.cinehub.backend.model.ShowSeat;
import com.cinehub.backend.model.ShowTime;
import com.cinehub.backend.model.Theatre;
import com.cinehub.backend.model.User;
import com.cinehub.backend.model.enums.MovieGenre;
import com.cinehub.backend.model.enums.Role;
import com.cinehub.backend.model.enums.SeatAvailabilityStatus;
import com.cinehub.backend.model.enums.SeatType;
import com.cinehub.backend.model.enums.ShowStatus;
import com.cinehub.backend.repository.MovieRepository;
import com.cinehub.backend.repository.ShowSeatRepository;
import com.cinehub.backend.repository.ShowTimeRepository;
import com.cinehub.backend.repository.TheatreRepository;
import com.cinehub.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final MovieRepository movieRepository;
    private final TheatreRepository theatreRepository;
    private final ShowTimeRepository showTimeRepository;
    private final ShowSeatRepository showSeatRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.demo-data:true}")
    private boolean seedDemoData;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Value("${app.admin.first-name:System}")
    private String adminFirstName;

    @Value("${app.admin.last-name:Admin}")
    private String adminLastName;

    @Override
    @Transactional
    public void run(String... args) {
        seedAdmin();

        if (!seedDemoData) {
            log.info("Demo data seeding disabled");
            return;
        }

        if (movieRepository.count() > 0 || theatreRepository.count() > 0 || showTimeRepository.count() > 0) {
            log.info("Skipping demo data seeding because catalog data already exists");
            return;
        }

        List<Movie> movies = movieRepository.saveAll(buildMovies());
        List<Theatre> theatres = theatreRepository.saveAll(buildTheatres());
        Map<String, Auditorium> auditoriums = indexAuditoriums(theatres);
        seedShowtimes(movies, auditoriums);
        log.info("Demo movies, theatres, and showtimes seeded successfully");
    }

    private void seedAdmin() {
        if (userRepository.existsByEmailIgnoreCase(adminEmail)) {
            return;
        }

        User admin = User.builder()
                .firstName(adminFirstName)
                .lastName(adminLastName)
                .email(adminEmail.toLowerCase())
                .password(passwordEncoder.encode(adminPassword))
                .role(Role.ROLE_ADMIN)
                .enabled(true)
                .emailVerified(true)
                .build();
        userRepository.save(admin);
        log.info("Seeded initial admin user {}", adminEmail);
    }

    private List<Movie> buildMovies() {
        return List.of(
                movie(
                        "Dune: Part Two",
                        "Paul Atreides rises with the Fremen while the political and spiritual war for Arrakis reaches a breaking point.",
                        "https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?auto=format&fit=crop&w=900&q=80",
                        "https://www.youtube.com/watch?v=Way9Dexny3w",
                        166,
                        "English",
                        "UA13+",
                        LocalDate.of(2024, 3, 1),
                        Set.of(MovieGenre.ACTION, MovieGenre.ADVENTURE, MovieGenre.SCI_FI)
                ),
                movie(
                        "Deadpool & Wolverine",
                        "A multiversal mess of chaos, sharp humor, and superhero carnage that teams up two fan favorites.",
                        "https://images.unsplash.com/photo-1517604931442-7e0c8ed2963c?auto=format&fit=crop&w=900&q=80",
                        "https://www.youtube.com/watch?v=73_1biulkYk",
                        127,
                        "English",
                        "A",
                        LocalDate.of(2024, 7, 26),
                        Set.of(MovieGenre.ACTION, MovieGenre.COMEDY, MovieGenre.SCI_FI)
                ),
                movie(
                        "Inside Out 2",
                        "Riley enters her teen years and discovers that the emotional console has room for a few more very loud feelings.",
                        "https://images.unsplash.com/photo-1460881680858-30d872d5b530?auto=format&fit=crop&w=900&q=80",
                        "https://www.youtube.com/watch?v=LEjhY15eCx0",
                        96,
                        "English",
                        "U",
                        LocalDate.of(2024, 6, 14),
                        Set.of(MovieGenre.ANIMATION, MovieGenre.COMEDY, MovieGenre.FAMILY)
                ),
                movie(
                        "Kalki 2898 AD",
                        "In a dystopian future, myth, rebellion, and prophecy collide inside a massive science-fiction spectacle.",
                        "https://images.unsplash.com/photo-1524985069026-dd778a71c7b4?auto=format&fit=crop&w=900&q=80",
                        "https://www.youtube.com/watch?v=BfCIPsEGAS8",
                        176,
                        "Hindi",
                        "UA13+",
                        LocalDate.of(2024, 6, 27),
                        Set.of(MovieGenre.ACTION, MovieGenre.DRAMA, MovieGenre.SCI_FI)
                ),
                movie(
                        "Interstellar Re-Run",
                        "A special-format re-release that sends audiences back through wormholes, memory, gravity, and time.",
                        "https://images.unsplash.com/photo-1440404653325-ab127d49abc1?auto=format&fit=crop&w=900&q=80",
                        "https://www.youtube.com/watch?v=zSWdZVtXT7E",
                        169,
                        "English",
                        "UA",
                        LocalDate.of(2024, 9, 27),
                        Set.of(MovieGenre.ADVENTURE, MovieGenre.DRAMA, MovieGenre.SCI_FI)
                )
        );
    }

    private Movie movie(String title,
                        String description,
                        String posterUrl,
                        String trailerUrl,
                        int durationMinutes,
                        String language,
                        String certificate,
                        LocalDate releaseDate,
                        Set<MovieGenre> genres) {
        return Movie.builder()
                .title(title)
                .description(description)
                .posterUrl(posterUrl)
                .trailerUrl(trailerUrl)
                .durationMinutes(durationMinutes)
                .language(language)
                .certificateRating(certificate)
                .releaseDate(releaseDate)
                .genres(new LinkedHashSet<>(genres))
                .active(true)
                .build();
    }

    private List<Theatre> buildTheatres() {
        return List.of(
                theatre(
                        "CineHub Nexus",
                        "Bengaluru",
                        "Koramangala",
                        "55 Residency Road, Koramangala, Bengaluru",
                        BigDecimal.valueOf(12.9352),
                        BigDecimal.valueOf(77.6245),
                        List.of(
                                new AuditoriumSpec("Aura Screen", 8, 12),
                                new AuditoriumSpec("Luxe Screen", 10, 10)
                        )
                ),
                theatre(
                        "CineHub Skyline",
                        "Mumbai",
                        "Andheri West",
                        "88 Link Road, Andheri West, Mumbai",
                        BigDecimal.valueOf(19.1368),
                        BigDecimal.valueOf(72.8271),
                        List.of(
                                new AuditoriumSpec("Icon Screen", 9, 11),
                                new AuditoriumSpec("Studio Screen", 7, 10)
                        )
                )
        );
    }

    private Theatre theatre(String name,
                            String city,
                            String area,
                            String address,
                            BigDecimal latitude,
                            BigDecimal longitude,
                            List<AuditoriumSpec> specs) {
        Theatre theatre = Theatre.builder()
                .name(name)
                .city(city)
                .area(area)
                .address(address)
                .latitude(latitude)
                .longitude(longitude)
                .build();

        List<Auditorium> auditoriums = new ArrayList<>();
        for (AuditoriumSpec spec : specs) {
            Auditorium auditorium = Auditorium.builder()
                    .theatre(theatre)
                    .name(spec.name())
                    .rowsCount(spec.rowsCount())
                    .seatsPerRow(spec.seatsPerRow())
                    .build();
            auditorium.setSeats(buildSeats(auditorium, spec.rowsCount(), spec.seatsPerRow()));
            auditoriums.add(auditorium);
        }
        theatre.setAuditoriums(auditoriums);
        return theatre;
    }

    private List<Seat> buildSeats(Auditorium auditorium, int rowsCount, int seatsPerRow) {
        List<Seat> seats = new ArrayList<>();
        for (int rowIndex = 0; rowIndex < rowsCount; rowIndex++) {
            String rowLabel = String.valueOf((char) ('A' + rowIndex));
            SeatType seatType = resolveSeatType(rowIndex, rowsCount);
            BigDecimal multiplier = seatMultiplier(seatType);
            for (int seatNumber = 1; seatNumber <= seatsPerRow; seatNumber++) {
                seats.add(Seat.builder()
                        .auditorium(auditorium)
                        .rowLabel(rowLabel)
                        .seatNumber(seatNumber)
                        .displayLabel(rowLabel + seatNumber)
                        .seatType(seatType)
                        .priceMultiplier(multiplier)
                        .build());
            }
        }
        return seats;
    }

    private void seedShowtimes(List<Movie> movies, Map<String, Auditorium> auditoriums) {
        Map<String, Movie> movieMap = new HashMap<>();
        movies.forEach(movie -> movieMap.put(movie.getTitle(), movie));
        LocalDate startDate = LocalDate.now();

        for (int dayOffset = 0; dayOffset < 5; dayOffset++) {
            LocalDate showDate = startDate.plusDays(dayOffset);
            createShowtime(movieMap.get("Dune: Part Two"), auditoriums.get("CineHub Nexus|Aura Screen"), showDate.atTime(10, 0), 260);
            createShowtime(movieMap.get("Deadpool & Wolverine"), auditoriums.get("CineHub Nexus|Aura Screen"), showDate.atTime(14, 15), 300);
            createShowtime(movieMap.get("Interstellar Re-Run"), auditoriums.get("CineHub Nexus|Aura Screen"), showDate.atTime(19, 0), 280);

            createShowtime(movieMap.get("Inside Out 2"), auditoriums.get("CineHub Nexus|Luxe Screen"), showDate.atTime(11, 30), 220);
            createShowtime(movieMap.get("Kalki 2898 AD"), auditoriums.get("CineHub Nexus|Luxe Screen"), showDate.atTime(16, 0), 320);

            createShowtime(movieMap.get("Deadpool & Wolverine"), auditoriums.get("CineHub Skyline|Icon Screen"), showDate.atTime(9, 45), 290);
            createShowtime(movieMap.get("Dune: Part Two"), auditoriums.get("CineHub Skyline|Icon Screen"), showDate.atTime(13, 45), 260);
            createShowtime(movieMap.get("Kalki 2898 AD"), auditoriums.get("CineHub Skyline|Icon Screen"), showDate.atTime(18, 45), 340);

            createShowtime(movieMap.get("Inside Out 2"), auditoriums.get("CineHub Skyline|Studio Screen"), showDate.atTime(10, 30), 210);
            createShowtime(movieMap.get("Interstellar Re-Run"), auditoriums.get("CineHub Skyline|Studio Screen"), showDate.atTime(17, 30), 250);
        }
    }

    private void createShowtime(Movie movie, Auditorium auditorium, LocalDateTime startsAt, int basePrice) {
        ShowTime showTime = ShowTime.builder()
                .movie(movie)
                .auditorium(auditorium)
                .startsAt(startsAt)
                .endsAt(startsAt.plusMinutes(movie.getDurationMinutes()))
                .showDate(startsAt.toLocalDate())
                .basePrice(BigDecimal.valueOf(basePrice))
                .status(ShowStatus.SCHEDULED)
                .build();
        ShowTime savedShow = showTimeRepository.save(showTime);

        List<ShowSeat> showSeats = auditorium.getSeats().stream()
                .map(seat -> ShowSeat.builder()
                        .showTime(savedShow)
                        .seat(seat)
                        .status(SeatAvailabilityStatus.AVAILABLE)
                        .bookedPrice(savedShow.getBasePrice().multiply(seat.getPriceMultiplier()).setScale(2, RoundingMode.HALF_UP))
                        .build())
                .toList();
        showSeatRepository.saveAll(showSeats);
    }

    private Map<String, Auditorium> indexAuditoriums(List<Theatre> theatres) {
        Map<String, Auditorium> auditoriums = new HashMap<>();
        for (Theatre theatre : theatres) {
            for (Auditorium auditorium : theatre.getAuditoriums()) {
                auditoriums.put(theatre.getName() + "|" + auditorium.getName(), auditorium);
            }
        }
        return auditoriums;
    }

    private SeatType resolveSeatType(int rowIndex, int totalRows) {
        if (rowIndex >= totalRows - 1) {
            return SeatType.RECLINER;
        }
        if (rowIndex >= totalRows - 3) {
            return SeatType.PREMIUM;
        }
        return SeatType.REGULAR;
    }

    private BigDecimal seatMultiplier(SeatType seatType) {
        return switch (seatType) {
            case REGULAR -> BigDecimal.valueOf(1.00);
            case PREMIUM -> BigDecimal.valueOf(1.25);
            case RECLINER -> BigDecimal.valueOf(1.75);
        };
    }

    private record AuditoriumSpec(String name, int rowsCount, int seatsPerRow) {
    }
}
