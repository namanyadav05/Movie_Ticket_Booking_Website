import { startTransition, useDeferredValue, useEffect, useMemo, useState } from "react";
import { useSearchParams } from "react-router-dom";
import FilterBar from "../components/FilterBar";
import MovieCard from "../components/MovieCard";
import { catalogApi } from "../api/client";

function todayString() {
  return new Date().toISOString().slice(0, 10);
}

function readFilters(searchParams) {
  return {
    search: searchParams.get("search") || "",
    date: searchParams.get("date") || todayString(),
    city: searchParams.get("city") || "",
    genre: searchParams.get("genre") || "",
    sortBy: searchParams.get("sortBy") || "",
  };
}

export default function HomePage() {
  const [searchParams, setSearchParams] = useSearchParams();
  const filters = readFilters(searchParams);
  const [movies, setMovies] = useState([]);
  const [cities, setCities] = useState([]);
  const [theatres, setTheatres] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const deferredSearch = useDeferredValue(filters.search);

  useEffect(() => {
    if (!searchParams.get("date")) {
      const nextParams = new URLSearchParams(searchParams);
      nextParams.set("date", todayString());
      setSearchParams(nextParams, { replace: true });
    }
  }, [searchParams, setSearchParams]);

  useEffect(() => {
    let active = true;

    async function loadCatalog() {
      try {
        setLoading(true);
        setError("");

        const [movieData, cityData] = await Promise.all([
          catalogApi.getMovies({ ...filters, search: deferredSearch }),
          catalogApi.getCities(),
        ]);

        if (!active) {
          return;
        }

        setMovies(movieData);
        setCities(cityData);
      } catch (nextError) {
        if (active) {
          setError(nextError.message);
        }
      } finally {
        if (active) {
          setLoading(false);
        }
      }
    }

    loadCatalog();
    return () => {
      active = false;
    };
  }, [filters.date, filters.city, filters.genre, filters.sortBy, deferredSearch]);

  useEffect(() => {
    let active = true;

    async function loadTheatres() {
      try {
        const data = await catalogApi.getTheatres({});
        if (active) {
          setTheatres(data);
        }
      } catch {
        if (active) {
          setTheatres([]);
        }
      }
    }

    loadTheatres();
    return () => {
      active = false;
    };
  }, []);

  const onFilterChange = (key, value) => {
    startTransition(() => {
      const nextParams = new URLSearchParams(searchParams);
      if (value) {
        nextParams.set(key, value);
      } else {
        nextParams.delete(key);
      }
      if (!nextParams.get("date")) {
        nextParams.set("date", todayString());
      }
      setSearchParams(nextParams);
    });
  };

  const resetFilters = () => {
    startTransition(() => {
      const nextParams = new URLSearchParams();
      nextParams.set("date", todayString());
      setSearchParams(nextParams);
    });
  };

  const featuredGenres = useMemo(
    () => Array.from(new Set(movies.flatMap((movie) => movie.genres))).slice(0, 8),
    [movies]
  );

  const visibleTheatres = useMemo(() => {
    const source = filters.city
      ? theatres.filter((theatre) => theatre.city?.toLowerCase() === filters.city.toLowerCase())
      : theatres;

    return source.slice(0, 6);
  }, [filters.city, theatres]);

  return (
    <div className="stack-lg">
      <section className="home-banner">
        <div className="home-banner__main">
          <span className="eyebrow">Movies in {filters.city || "your city"}</span>
          <h1>Book movie tickets online</h1>
          <p>
            Browse what is now showing, compare theatres, and reserve seats through a simple clean
            ticketing flow.
          </p>

          <div className="home-stats">
            <div className="home-stat">
              <strong>{movies.length}</strong>
              <span>Now showing</span>
            </div>
            <div className="home-stat">
              <strong>{visibleTheatres.length}</strong>
              <span>{filters.city ? `Cinemas in ${filters.city}` : "Popular cinemas"}</span>
            </div>
            <div className="home-stat">
              <strong>{filters.date}</strong>
              <span>Selected date</span>
            </div>
          </div>
        </div>

        <aside className="home-banner__promo">
          <span className="home-banner__tag">Weekend booking made simple</span>
          <h2>Find a show, pick a theatre, and lock your seats in minutes.</h2>
          <p>
            The browsing experience is intentionally cleaner and more familiar, inspired by modern
            movie-ticket discovery patterns.
          </p>
        </aside>
      </section>

      <FilterBar cities={cities} filters={filters} onChange={onFilterChange} onReset={resetFilters} />

      {featuredGenres.length > 0 && (
        <section className="section-card section-card--compact">
          <div className="section-card__head">
            <div>
              <h2>Browse by genre</h2>
              <p>Quick shortcuts for the most visible categories in the current catalogue.</p>
            </div>
          </div>
          <div className="quick-filter-row">
            {featuredGenres.map((genre) => (
              <button
                className={`quick-filter ${filters.genre === genre ? "quick-filter--active" : ""}`}
                key={genre}
                onClick={() => onFilterChange("genre", filters.genre === genre ? "" : genre)}
                type="button"
              >
                {genre.replace("_", " ")}
              </button>
            ))}
          </div>
        </section>
      )}

      {error && <div className="banner banner--error">{error}</div>}

      <section className="section-card">
        <div className="section-card__head">
          <div>
            <h2>Recommended Movies</h2>
            <p>
              {filters.search
                ? `Showing titles that match "${filters.search}".`
                : "Pick from the most relevant titles currently running."}
            </p>
          </div>
          <span className="section-card__meta">{movies.length} titles</span>
        </div>

        {loading ? (
          <div className="empty-state">Loading the latest show lineup...</div>
        ) : movies.length === 0 ? (
          <div className="empty-state">No movies matched those filters. Try another date or city.</div>
        ) : (
          <section className="movie-grid">
            {movies.map((movie) => (
              <MovieCard city={filters.city} date={filters.date} key={movie.id} movie={movie} />
            ))}
          </section>
        )}
      </section>

      <section className="section-card" id="cinemas">
        <div className="section-card__head">
          <div>
            <h2>Popular Cinemas</h2>
            <p>
              {filters.city
                ? `Simple city-based listing for ${filters.city}.`
                : "Simple theatre listing for browsing and booking."}
            </p>
          </div>
        </div>

        <div className="cinema-grid">
          {visibleTheatres.map((theatre) => (
            <article className="cinema-card" key={theatre.id}>
              <div>
                <h3>{theatre.name}</h3>
                <p>
                  {theatre.area ? `${theatre.area}, ` : ""}
                  {theatre.city}
                </p>
              </div>
              <div className="cinema-card__meta">
                <strong>{theatre.city}</strong>
                <span>{theatre.auditoriums.length} screens</span>
              </div>
            </article>
          ))}
        </div>
      </section>
    </div>
  );
}
