import { GENRE_OPTIONS, SORT_OPTIONS } from "../constants";

export default function FilterBar({ filters, cities, onChange, onReset }) {
  return (
    <section className="filter-bar">
      <div className="filter-bar__summary">
        <strong>Filter movies</strong>
        <p>
          {filters.search
            ? `Showing results for "${filters.search}"`
            : "Use date, city, genre, and sorting to narrow down showtimes."}
        </p>
      </div>

      <label className="field">
        <span>Date</span>
        <input
          type="date"
          value={filters.date}
          onChange={(event) => onChange("date", event.target.value)}
        />
      </label>

      <label className="field">
        <span>City</span>
        <select value={filters.city} onChange={(event) => onChange("city", event.target.value)}>
          <option value="">All cities</option>
          {cities.map((city) => (
            <option key={city} value={city}>
              {city}
            </option>
          ))}
        </select>
      </label>

      <label className="field">
        <span>Genre</span>
        <select value={filters.genre} onChange={(event) => onChange("genre", event.target.value)}>
          <option value="">All genres</option>
          {GENRE_OPTIONS.map((genre) => (
            <option key={genre} value={genre}>
              {genre.replace("_", " ")}
            </option>
          ))}
        </select>
      </label>

      <label className="field">
        <span>Sort</span>
        <select value={filters.sortBy} onChange={(event) => onChange("sortBy", event.target.value)}>
          {SORT_OPTIONS.map((option) => (
            <option key={option.value || "default"} value={option.value}>
              {option.label}
            </option>
          ))}
        </select>
      </label>

      <button className="button button--ghost filter-bar__reset" onClick={onReset} type="button">
        Clear filters
      </button>
    </section>
  );
}
