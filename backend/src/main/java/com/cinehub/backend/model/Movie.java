package com.cinehub.backend.model;

import com.cinehub.backend.model.enums.MovieGenre;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "movies")
public class Movie extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 180)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, length = 255)
    private String posterUrl;

    @Column(length = 255)
    private String trailerUrl;

    @Column(nullable = false)
    private Integer durationMinutes;

    @Column(nullable = false, length = 60)
    private String language;

    @Column(nullable = false, length = 20)
    private String certificateRating;

    @Column(nullable = false)
    private LocalDate releaseDate;

    @Column(nullable = false)
    private boolean active;

    @Builder.Default
    @ElementCollection(fetch = FetchType.EAGER, targetClass = MovieGenre.class)
    @CollectionTable(name = "movie_genres", joinColumns = @JoinColumn(name = "movie_id"))
    @Column(name = "genre", nullable = false, length = 30)
    @Enumerated(EnumType.STRING)
    private Set<MovieGenre> genres = new LinkedHashSet<>();

    @Builder.Default
    @OneToMany(mappedBy = "movie")
    private List<ShowTime> showTimes = new ArrayList<>();
}

