import { Link } from "react-router-dom";

function formatShowTime(startsAt) {
  return new Date(startsAt).toLocaleTimeString([], {
    hour: "2-digit",
    minute: "2-digit",
  });
}

export default function MovieCard({ movie, date, city }) {
  const nextShow = movie.showTimes?.[0];
  const query = new URLSearchParams();

  if (date) {
    query.set("date", date);
  }
  if (city) {
    query.set("city", city);
  }

  const href = `/movies/${movie.id}${query.toString() ? `?${query.toString()}` : ""}`;

  return (
    <article className="movie-card">
      <Link className="movie-card__poster-link" to={href}>
        <div className="movie-card__poster" style={{ backgroundImage: `url(${movie.posterUrl})` }}>
          <div className="movie-card__badge-row">
            <span className="movie-card__certificate">{movie.certificateRating}</span>
          </div>
        </div>
      </Link>

      <div className="movie-card__content">
        <Link className="movie-card__title" to={href}>
          {movie.title}
        </Link>
        <p className="movie-card__subtext">
          {movie.genres.slice(0, 3).map((genre) => genre.replace("_", " ")).join(", ")}
        </p>
        <p className="movie-card__subtext">
          {movie.language} | {movie.durationMinutes} min
        </p>
        <div className="movie-card__footer">
          <div className="movie-card__show">
            <strong>{nextShow ? formatShowTime(nextShow.startsAt) : "No shows"}</strong>
            <span>
              {nextShow
                ? `${nextShow.theatreName} | ${nextShow.auditoriumName}`
                : "Choose another date"}
            </span>
          </div>
          <Link className="button button--compact" to={href}>
            Book tickets
          </Link>
        </div>
      </div>
    </article>
  );
}
