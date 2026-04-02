import { startTransition, useEffect, useMemo, useState } from "react";
import { adminApi } from "../api/client";
import { GENRE_OPTIONS } from "../constants";
import { useAuth } from "../context/AuthContext";

const TABS = [
  { id: "overview", label: "Overview" },
  { id: "movies", label: "Movies" },
  { id: "theatres", label: "Theatres" },
  { id: "showtimes", label: "Showtimes" },
  { id: "users", label: "Users" },
  { id: "reservations", label: "Reservations" },
];

const initialMovieForm = {
  title: "",
  description: "",
  posterUrl: "",
  trailerUrl: "",
  durationMinutes: 120,
  language: "English",
  certificateRating: "UA13+",
  releaseDate: "",
  genres: ["ACTION"],
  active: true,
};

const initialTheatreForm = {
  name: "",
  city: "",
  area: "",
  address: "",
  latitude: "",
  longitude: "",
  auditoriums: [{ name: "", rowsCount: 8, seatsPerRow: 10 }],
};

const initialShowtimeForm = {
  movieId: "",
  auditoriumId: "",
  startsAt: "",
  basePrice: 250,
};

function todayString() {
  return new Date().toISOString().slice(0, 10);
}

export default function AdminPage() {
  const { token } = useAuth();
  const [activeTab, setActiveTab] = useState("overview");
  const [dashboard, setDashboard] = useState(null);
  const [movieRevenue, setMovieRevenue] = useState([]);
  const [showtimeReport, setShowtimeReport] = useState([]);
  const [movies, setMovies] = useState([]);
  const [theatres, setTheatres] = useState([]);
  const [showtimes, setShowtimes] = useState([]);
  const [users, setUsers] = useState([]);
  const [reservations, setReservations] = useState([]);
  const [movieForm, setMovieForm] = useState(initialMovieForm);
  const [theatreForm, setTheatreForm] = useState(initialTheatreForm);
  const [showtimeForm, setShowtimeForm] = useState(initialShowtimeForm);
  const [editingMovieId, setEditingMovieId] = useState(null);
  const [editingTheatreId, setEditingTheatreId] = useState(null);
  const [editingShowtimeId, setEditingShowtimeId] = useState(null);
  const [showtimeDate, setShowtimeDate] = useState(todayString());
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");
  const [loading, setLoading] = useState(true);

  const auditoriums = useMemo(
    () =>
      theatres.flatMap((theatre) =>
        theatre.auditoriums.map((auditorium) => ({
          ...auditorium,
          theatreId: theatre.id,
          theatreName: theatre.name,
          city: theatre.city,
        }))
      ),
    [theatres]
  );

  async function loadAdminData() {
    try {
      setLoading(true);
      setError("");
      const [
        dashboardData,
        movieRevenueData,
        showtimeReportData,
        userData,
        reservationData,
        movieData,
        theatreData,
        showtimeData,
      ] = await Promise.all([
        adminApi.getDashboard(token),
        adminApi.getMovieRevenue(token),
        adminApi.getShowtimeReport(token),
        adminApi.getUsers(token),
        adminApi.getReservations(token),
        adminApi.getMovies(token),
        adminApi.getTheatres(token),
        adminApi.getShowtimes(token, { date: showtimeDate }),
      ]);

      setDashboard(dashboardData);
      setMovieRevenue(movieRevenueData);
      setShowtimeReport(showtimeReportData);
      setUsers(userData);
      setReservations(reservationData);
      setMovies(movieData);
      setTheatres(theatreData);
      setShowtimes(showtimeData);
    } catch (nextError) {
      setError(nextError.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadAdminData();
  }, [token, showtimeDate]);

  const resetMovieForm = () => {
    setMovieForm(initialMovieForm);
    setEditingMovieId(null);
  };

  const resetTheatreForm = () => {
    setTheatreForm(initialTheatreForm);
    setEditingTheatreId(null);
  };

  const resetShowtimeForm = () => {
    setShowtimeForm(initialShowtimeForm);
    setEditingShowtimeId(null);
  };

  async function handleMovieSubmit(event) {
    event.preventDefault();
    try {
      setError("");
      setMessage("");
      const payload = {
        ...movieForm,
        durationMinutes: Number(movieForm.durationMinutes),
        genres: movieForm.genres,
      };
      if (editingMovieId) {
        await adminApi.updateMovie(token, editingMovieId, payload);
        setMessage("Movie updated successfully.");
      } else {
        await adminApi.createMovie(token, payload);
        setMessage("Movie created successfully.");
      }
      resetMovieForm();
      await loadAdminData();
    } catch (nextError) {
      setError(nextError.message);
    }
  }

  async function handleDeleteMovie(movieId) {
    try {
      setError("");
      setMessage("");
      await adminApi.deleteMovie(token, movieId);
      setMessage("Movie deleted.");
      await loadAdminData();
    } catch (nextError) {
      setError(nextError.message);
    }
  }

  async function handleTheatreSubmit(event) {
    event.preventDefault();
    try {
      setError("");
      setMessage("");
      const payload = {
        ...theatreForm,
        latitude: theatreForm.latitude ? Number(theatreForm.latitude) : null,
        longitude: theatreForm.longitude ? Number(theatreForm.longitude) : null,
        auditoriums: theatreForm.auditoriums.map((auditorium) => ({
          ...auditorium,
          rowsCount: Number(auditorium.rowsCount),
          seatsPerRow: Number(auditorium.seatsPerRow),
        })),
      };
      if (editingTheatreId) {
        await adminApi.updateTheatre(token, editingTheatreId, payload);
        setMessage("Theatre updated successfully.");
      } else {
        await adminApi.createTheatre(token, payload);
        setMessage("Theatre created successfully.");
      }
      resetTheatreForm();
      await loadAdminData();
    } catch (nextError) {
      setError(nextError.message);
    }
  }

  async function handleDeleteTheatre(theatreId) {
    try {
      setError("");
      setMessage("");
      await adminApi.deleteTheatre(token, theatreId);
      setMessage("Theatre deleted.");
      await loadAdminData();
    } catch (nextError) {
      setError(nextError.message);
    }
  }

  async function handleShowtimeSubmit(event) {
    event.preventDefault();
    try {
      setError("");
      setMessage("");
      const payload = {
        movieId: Number(showtimeForm.movieId),
        auditoriumId: Number(showtimeForm.auditoriumId),
        startsAt: showtimeForm.startsAt,
        basePrice: Number(showtimeForm.basePrice),
      };
      if (editingShowtimeId) {
        await adminApi.updateShowtime(token, editingShowtimeId, payload);
        setMessage("Showtime updated successfully.");
      } else {
        await adminApi.createShowtime(token, payload);
        setMessage("Showtime created successfully.");
      }
      resetShowtimeForm();
      await loadAdminData();
    } catch (nextError) {
      setError(nextError.message);
    }
  }

  async function handleDeleteShowtime(showtimeId) {
    try {
      setError("");
      setMessage("");
      await adminApi.deleteShowtime(token, showtimeId);
      setMessage("Showtime deleted.");
      await loadAdminData();
    } catch (nextError) {
      setError(nextError.message);
    }
  }

  async function handleRoleChange(userId, role) {
    try {
      setError("");
      await adminApi.updateUserRole(token, userId, role);
      await loadAdminData();
    } catch (nextError) {
      setError(nextError.message);
    }
  }

  const statCards = dashboard
    ? [
        { label: "Booked reservations", value: dashboard.totalReservations },
        { label: "Tickets sold", value: dashboard.ticketsSold },
        { label: "Revenue", value: `INR ${Number(dashboard.totalRevenue).toFixed(2)}` },
        { label: "Occupancy", value: `${dashboard.occupancyRate}%` },
      ]
    : [];

  return (
    <div className="stack-lg">
      <section className="section-heading">
        <div>
          <span className="eyebrow">Admin workspace</span>
          <h1>Operate the catalogue, showtimes, roles, and reports</h1>
        </div>
        <p>Everything needed to run the movie reservation flow is available from this dashboard.</p>
      </section>

      {message && <div className="banner banner--success">{message}</div>}
      {error && <div className="banner banner--error">{error}</div>}

      <div className="tab-strip">
        {TABS.map((tab) => (
          <button
            className={`tab-strip__button ${activeTab === tab.id ? "tab-strip__button--active" : ""}`}
            key={tab.id}
            onClick={() => startTransition(() => setActiveTab(tab.id))}
            type="button"
          >
            {tab.label}
          </button>
        ))}
      </div>

      {loading ? (
        <div className="empty-state">Loading admin workspace...</div>
      ) : (
        <>
          {activeTab === "overview" && (
            <section className="stack-lg">
              <div className="stats-grid">
                {statCards.map((card) => (
                  <article className="panel stat-panel" key={card.label}>
                    <span>{card.label}</span>
                    <strong>{card.value}</strong>
                  </article>
                ))}
              </div>

              <div className="admin-grid admin-grid--reports">
                <div className="panel">
                  <div className="panel__header">
                    <h2>Top revenue movies</h2>
                  </div>
                  <div className="table-list">
                    {movieRevenue.map((item) => (
                      <div className="table-row" key={item.movieId}>
                        <div>
                          <strong>{item.movieTitle}</strong>
                          <span>{item.reservationCount} reservations</span>
                        </div>
                        <div>
                          <strong>INR {Number(item.revenue).toFixed(2)}</strong>
                          <span>{item.seatsBooked} seats</span>
                        </div>
                      </div>
                    ))}
                  </div>
                </div>

                <div className="panel">
                  <div className="panel__header">
                    <h2>Showtime occupancy</h2>
                  </div>
                  <div className="table-list">
                    {showtimeReport.slice(0, 10).map((item) => (
                      <div className="table-row" key={item.showTimeId}>
                        <div>
                          <strong>{item.movieTitle}</strong>
                          <span>
                            {item.theatreName} • {item.auditoriumName}
                          </span>
                        </div>
                        <div>
                          <strong>{item.occupancyRate}%</strong>
                          <span>
                            {item.bookedSeats}/{item.totalSeats} seats
                          </span>
                        </div>
                      </div>
                    ))}
                  </div>
                </div>
              </div>
            </section>
          )}

          {activeTab === "movies" && (
            <section className="admin-grid">
              <form className="panel form-grid" onSubmit={handleMovieSubmit}>
                <div className="panel__header">
                  <h2>{editingMovieId ? "Edit movie" : "Add movie"}</h2>
                  {editingMovieId && (
                    <button className="button button--ghost" onClick={resetMovieForm} type="button">
                      Reset
                    </button>
                  )}
                </div>

                <label className="field">
                  <span>Title</span>
                  <input value={movieForm.title} onChange={(e) => setMovieForm((v) => ({ ...v, title: e.target.value }))} required />
                </label>
                <label className="field">
                  <span>Description</span>
                  <textarea value={movieForm.description} onChange={(e) => setMovieForm((v) => ({ ...v, description: e.target.value }))} rows="4" required />
                </label>
                <label className="field">
                  <span>Poster URL</span>
                  <input value={movieForm.posterUrl} onChange={(e) => setMovieForm((v) => ({ ...v, posterUrl: e.target.value }))} required />
                </label>
                <label className="field">
                  <span>Trailer URL</span>
                  <input value={movieForm.trailerUrl} onChange={(e) => setMovieForm((v) => ({ ...v, trailerUrl: e.target.value }))} />
                </label>
                <div className="form-grid form-grid--two">
                  <label className="field">
                    <span>Duration</span>
                    <input type="number" value={movieForm.durationMinutes} onChange={(e) => setMovieForm((v) => ({ ...v, durationMinutes: e.target.value }))} required />
                  </label>
                  <label className="field">
                    <span>Language</span>
                    <input value={movieForm.language} onChange={(e) => setMovieForm((v) => ({ ...v, language: e.target.value }))} required />
                  </label>
                </div>
                <div className="form-grid form-grid--two">
                  <label className="field">
                    <span>Certificate</span>
                    <input value={movieForm.certificateRating} onChange={(e) => setMovieForm((v) => ({ ...v, certificateRating: e.target.value }))} required />
                  </label>
                  <label className="field">
                    <span>Release date</span>
                    <input type="date" value={movieForm.releaseDate} onChange={(e) => setMovieForm((v) => ({ ...v, releaseDate: e.target.value }))} required />
                  </label>
                </div>
                <div className="field">
                  <span>Genres</span>
                  <div className="checkbox-grid">
                    {GENRE_OPTIONS.map((genre) => (
                      <label className="checkbox-pill" key={genre}>
                        <input
                          checked={movieForm.genres.includes(genre)}
                          onChange={() =>
                            setMovieForm((current) => ({
                              ...current,
                              genres: current.genres.includes(genre)
                                ? current.genres.filter((item) => item !== genre)
                                : [...current.genres, genre],
                            }))
                          }
                          type="checkbox"
                        />
                        <span>{genre.replace("_", " ")}</span>
                      </label>
                    ))}
                  </div>
                </div>
                <label className="checkbox-inline">
                  <input checked={movieForm.active} onChange={(e) => setMovieForm((v) => ({ ...v, active: e.target.checked }))} type="checkbox" />
                  <span>Active for booking</span>
                </label>
                <button className="button button--full" type="submit">
                  {editingMovieId ? "Update movie" : "Create movie"}
                </button>
              </form>

              <div className="panel">
                <div className="panel__header">
                  <h2>Movie catalogue</h2>
                </div>
                <div className="table-list">
                  {movies.map((movie) => (
                    <div className="table-row table-row--stacked" key={movie.id}>
                      <div>
                        <strong>{movie.title}</strong>
                        <span>{movie.language} • {movie.showTimes.length} showtimes</span>
                      </div>
                      <div className="card-actions">
                        <button className="button button--ghost" onClick={() => {
                          setEditingMovieId(movie.id);
                          setMovieForm({
                            title: movie.title,
                            description: movie.description,
                            posterUrl: movie.posterUrl,
                            trailerUrl: movie.trailerUrl || "",
                            durationMinutes: movie.durationMinutes,
                            language: movie.language,
                            certificateRating: movie.certificateRating,
                            releaseDate: movie.releaseDate,
                            genres: movie.genres,
                            active: true,
                          });
                        }} type="button">
                          Edit
                        </button>
                        <button className="button button--danger" onClick={() => handleDeleteMovie(movie.id)} type="button">
                          Delete
                        </button>
                      </div>
                    </div>
                  ))}
                </div>
              </div>
            </section>
          )}

          {activeTab === "theatres" && (
            <section className="admin-grid">
              <form className="panel form-grid" onSubmit={handleTheatreSubmit}>
                <div className="panel__header">
                  <h2>{editingTheatreId ? "Edit theatre" : "Add theatre"}</h2>
                  {editingTheatreId && (
                    <button className="button button--ghost" onClick={resetTheatreForm} type="button">
                      Reset
                    </button>
                  )}
                </div>
                <div className="form-grid form-grid--two">
                  <label className="field">
                    <span>Name</span>
                    <input value={theatreForm.name} onChange={(e) => setTheatreForm((v) => ({ ...v, name: e.target.value }))} required />
                  </label>
                  <label className="field">
                    <span>City</span>
                    <input value={theatreForm.city} onChange={(e) => setTheatreForm((v) => ({ ...v, city: e.target.value }))} required />
                  </label>
                </div>
                <label className="field">
                  <span>Area</span>
                  <input value={theatreForm.area} onChange={(e) => setTheatreForm((v) => ({ ...v, area: e.target.value }))} />
                </label>
                <label className="field">
                  <span>Address</span>
                  <input value={theatreForm.address} onChange={(e) => setTheatreForm((v) => ({ ...v, address: e.target.value }))} required />
                </label>
                <div className="form-grid form-grid--two">
                  <label className="field">
                    <span>Latitude</span>
                    <input value={theatreForm.latitude} onChange={(e) => setTheatreForm((v) => ({ ...v, latitude: e.target.value }))} />
                  </label>
                  <label className="field">
                    <span>Longitude</span>
                    <input value={theatreForm.longitude} onChange={(e) => setTheatreForm((v) => ({ ...v, longitude: e.target.value }))} />
                  </label>
                </div>
                <div className="stack-sm">
                  <div className="panel__header">
                    <h3>Auditoriums</h3>
                    <button
                      className="button button--ghost"
                      onClick={() =>
                        setTheatreForm((current) => ({
                          ...current,
                          auditoriums: [...current.auditoriums, { name: "", rowsCount: 8, seatsPerRow: 10 }],
                        }))
                      }
                      type="button"
                    >
                      Add screen
                    </button>
                  </div>
                  {theatreForm.auditoriums.map((auditorium, index) => (
                    <div className="form-grid form-grid--three" key={`${auditorium.name}-${index}`}>
                      <label className="field">
                        <span>Name</span>
                        <input value={auditorium.name} onChange={(e) => {
                          const value = e.target.value;
                          setTheatreForm((current) => ({
                            ...current,
                            auditoriums: current.auditoriums.map((item, itemIndex) =>
                              itemIndex === index ? { ...item, name: value } : item
                            ),
                          }));
                        }} required />
                      </label>
                      <label className="field">
                        <span>Rows</span>
                        <input type="number" value={auditorium.rowsCount} onChange={(e) => {
                          const value = e.target.value;
                          setTheatreForm((current) => ({
                            ...current,
                            auditoriums: current.auditoriums.map((item, itemIndex) =>
                              itemIndex === index ? { ...item, rowsCount: value } : item
                            ),
                          }));
                        }} required />
                      </label>
                      <label className="field">
                        <span>Seats per row</span>
                        <input type="number" value={auditorium.seatsPerRow} onChange={(e) => {
                          const value = e.target.value;
                          setTheatreForm((current) => ({
                            ...current,
                            auditoriums: current.auditoriums.map((item, itemIndex) =>
                              itemIndex === index ? { ...item, seatsPerRow: value } : item
                            ),
                          }));
                        }} required />
                      </label>
                    </div>
                  ))}
                </div>
                <button className="button button--full" type="submit">
                  {editingTheatreId ? "Update theatre" : "Create theatre"}
                </button>
              </form>

              <div className="panel">
                <div className="panel__header">
                  <h2>Theatre network</h2>
                </div>
                <div className="table-list">
                  {theatres.map((theatre) => (
                    <div className="table-row table-row--stacked" key={theatre.id}>
                      <div>
                        <strong>{theatre.name}</strong>
                        <span>
                          {theatre.city} • {theatre.auditoriums.map((auditorium) => auditorium.name).join(", ")}
                        </span>
                      </div>
                      <div className="card-actions">
                        <button className="button button--ghost" onClick={() => {
                          setEditingTheatreId(theatre.id);
                          setTheatreForm({
                            name: theatre.name,
                            city: theatre.city,
                            area: theatre.area || "",
                            address: theatre.address,
                            latitude: theatre.latitude || "",
                            longitude: theatre.longitude || "",
                            auditoriums: theatre.auditoriums.map((auditorium) => ({
                              name: auditorium.name,
                              rowsCount: auditorium.rowsCount,
                              seatsPerRow: auditorium.seatsPerRow,
                            })),
                          });
                        }} type="button">
                          Edit
                        </button>
                        <button className="button button--danger" onClick={() => handleDeleteTheatre(theatre.id)} type="button">
                          Delete
                        </button>
                      </div>
                    </div>
                  ))}
                </div>
              </div>
            </section>
          )}

          {activeTab === "showtimes" && (
            <section className="admin-grid">
              <form className="panel form-grid" onSubmit={handleShowtimeSubmit}>
                <div className="panel__header">
                  <h2>{editingShowtimeId ? "Edit showtime" : "Schedule showtime"}</h2>
                  {editingShowtimeId && (
                    <button className="button button--ghost" onClick={resetShowtimeForm} type="button">
                      Reset
                    </button>
                  )}
                </div>
                <label className="field">
                  <span>Movie</span>
                  <select value={showtimeForm.movieId} onChange={(e) => setShowtimeForm((v) => ({ ...v, movieId: e.target.value }))} required>
                    <option value="">Select movie</option>
                    {movies.map((movie) => (
                      <option key={movie.id} value={movie.id}>
                        {movie.title}
                      </option>
                    ))}
                  </select>
                </label>
                <label className="field">
                  <span>Auditorium</span>
                  <select value={showtimeForm.auditoriumId} onChange={(e) => setShowtimeForm((v) => ({ ...v, auditoriumId: e.target.value }))} required>
                    <option value="">Select auditorium</option>
                    {auditoriums.map((auditorium) => (
                      <option key={auditorium.id} value={auditorium.id}>
                        {auditorium.theatreName} • {auditorium.name}
                      </option>
                    ))}
                  </select>
                </label>
                <label className="field">
                  <span>Start time</span>
                  <input type="datetime-local" value={showtimeForm.startsAt} onChange={(e) => setShowtimeForm((v) => ({ ...v, startsAt: e.target.value }))} required />
                </label>
                <label className="field">
                  <span>Base price</span>
                  <input type="number" value={showtimeForm.basePrice} onChange={(e) => setShowtimeForm((v) => ({ ...v, basePrice: e.target.value }))} required />
                </label>
                <button className="button button--full" type="submit">
                  {editingShowtimeId ? "Update showtime" : "Create showtime"}
                </button>
              </form>

              <div className="panel">
                <div className="panel__header">
                  <h2>Scheduled shows</h2>
                  <input className="mini-date" type="date" value={showtimeDate} onChange={(e) => setShowtimeDate(e.target.value)} />
                </div>
                <div className="table-list">
                  {showtimes.map((showtime) => (
                    <div className="table-row table-row--stacked" key={showtime.id}>
                      <div>
                        <strong>{showtime.theatreName} • {showtime.auditoriumName}</strong>
                        <span>
                          {new Date(showtime.startsAt).toLocaleString()} • {showtime.bookedSeats}/{showtime.totalSeats} booked
                        </span>
                      </div>
                      <div className="card-actions">
                        <button className="button button--ghost" onClick={() => {
                          setEditingShowtimeId(showtime.id);
                          const matchingMovie = movies.find((movie) => movie.showTimes.some((item) => item.id === showtime.id));
                          const matchingAuditorium = auditoriums.find((auditorium) => auditorium.name === showtime.auditoriumName && auditorium.theatreName === showtime.theatreName);
                          setShowtimeForm({
                            movieId: matchingMovie?.id || "",
                            auditoriumId: matchingAuditorium?.id || "",
                            startsAt: showtime.startsAt.slice(0, 16),
                            basePrice: showtime.basePrice,
                          });
                        }} type="button">
                          Edit
                        </button>
                        <button className="button button--danger" onClick={() => handleDeleteShowtime(showtime.id)} type="button">
                          Delete
                        </button>
                      </div>
                    </div>
                  ))}
                </div>
              </div>
            </section>
          )}

          {activeTab === "users" && (
            <section className="panel">
              <div className="panel__header">
                <h2>User roles</h2>
              </div>
              <div className="table-list">
                {users.map((user) => (
                  <div className="table-row" key={user.id}>
                    <div>
                      <strong>
                        {user.firstName} {user.lastName}
                      </strong>
                      <span>{user.email}</span>
                    </div>
                    <div className="table-row__actions">
                      <span>{user.emailVerified ? "Verified" : "Pending verification"}</span>
                      <select value={user.role} onChange={(e) => handleRoleChange(user.id, e.target.value)}>
                        <option value="ROLE_USER">ROLE_USER</option>
                        <option value="ROLE_ADMIN">ROLE_ADMIN</option>
                      </select>
                    </div>
                  </div>
                ))}
              </div>
            </section>
          )}

          {activeTab === "reservations" && (
            <section className="panel">
              <div className="panel__header">
                <h2>All reservations</h2>
              </div>
              <div className="table-list">
                {reservations.map((reservation) => (
                  <div className="table-row table-row--stacked" key={reservation.id}>
                    <div>
                      <strong>{reservation.movieTitle}</strong>
                      <span>
                        {reservation.theatreName} • {reservation.auditoriumName} • {reservation.seats.join(", ")}
                      </span>
                    </div>
                    <div>
                      <strong>{reservation.status}</strong>
                      <span>{reservation.bookingReference}</span>
                    </div>
                  </div>
                ))}
              </div>
            </section>
          )}
        </>
      )}
    </div>
  );
}
