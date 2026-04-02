import { useEffect, useMemo, useState } from "react";
import { useNavigate, useParams, useSearchParams } from "react-router-dom";
import SeatMap from "../components/SeatMap";
import { catalogApi, reservationApi } from "../api/client";
import { PAYMENT_OPTIONS } from "../constants";
import { useAuth } from "../context/AuthContext";

function todayString() {
  return new Date().toISOString().slice(0, 10);
}

function formatTime(startsAt) {
  return new Date(startsAt).toLocaleTimeString([], {
    hour: "2-digit",
    minute: "2-digit",
  });
}

export default function MovieDetailsPage() {
  const navigate = useNavigate();
  const { movieId } = useParams();
  const [searchParams, setSearchParams] = useSearchParams();
  const { isAuthenticated, token, user } = useAuth();
  const [movie, setMovie] = useState(null);
  const [seatLayout, setSeatLayout] = useState(null);
  const [selectedSeatIds, setSelectedSeatIds] = useState([]);
  const [selectedShowtimeId, setSelectedShowtimeId] = useState(null);
  const [paymentMethod, setPaymentMethod] = useState("UPI");
  const [demoPayment, setDemoPayment] = useState({ payerName: "", pin: "" });
  const [loading, setLoading] = useState(true);
  const [booking, setBooking] = useState(false);
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");

  const selectedDate = searchParams.get("date") || todayString();
  const selectedCity = searchParams.get("city") || "";
  const isDemoPayment = paymentMethod === "Demo Pay";

  useEffect(() => {
    if (!user) {
      return;
    }

    setDemoPayment((current) => {
      if (current.payerName.trim()) {
        return current;
      }

      const fullName = [user.firstName, user.lastName].filter(Boolean).join(" ").trim();
      return {
        ...current,
        payerName: fullName,
      };
    });
  }, [user]);

  useEffect(() => {
    let active = true;

    async function loadMovie() {
      try {
        setLoading(true);
        setError("");
        const data = await catalogApi.getMovie(movieId, {
          date: selectedDate,
          city: selectedCity,
        });

        if (!active) {
          return;
        }

        setMovie(data);
        if (data.showTimes.length > 0 && !data.showTimes.some((show) => show.id === selectedShowtimeId)) {
          setSelectedShowtimeId(data.showTimes[0].id);
        }
        if (data.showTimes.length === 0) {
          setSelectedShowtimeId(null);
        }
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

    loadMovie();
    return () => {
      active = false;
    };
  }, [movieId, selectedDate, selectedCity, selectedShowtimeId]);

  useEffect(() => {
    if (!selectedShowtimeId) {
      setSeatLayout(null);
      return undefined;
    }

    let active = true;
    let timer;

    async function loadSeatLayout() {
      try {
        const layout = await catalogApi.getSeatLayout(selectedShowtimeId);
        if (active) {
          setSeatLayout(layout);
          setSelectedSeatIds((current) =>
            current.filter((seatId) =>
              layout.rows.some((row) =>
                row.seats.some((seat) => seat.showSeatId === seatId && seat.status !== "BOOKED")
              )
            )
          );
        }
      } catch (nextError) {
        if (active) {
          setError(nextError.message);
        }
      }
    }

    loadSeatLayout();
    timer = window.setInterval(loadSeatLayout, 12000);

    return () => {
      active = false;
      window.clearInterval(timer);
    };
  }, [selectedShowtimeId]);

  const selectedSeats = useMemo(() => {
    if (!seatLayout) {
      return [];
    }

    return seatLayout.rows
      .flatMap((row) => row.seats)
      .filter((seat) => selectedSeatIds.includes(seat.showSeatId));
  }, [seatLayout, selectedSeatIds]);

  const selectedShowtime = movie?.showTimes?.find((show) => show.id === selectedShowtimeId) || null;
  const totalAmount = selectedSeats.reduce((sum, seat) => sum + Number(seat.price), 0);

  const updateQuery = (key, value) => {
    const nextParams = new URLSearchParams(searchParams);
    if (value) {
      nextParams.set(key, value);
    } else {
      nextParams.delete(key);
    }
    setSearchParams(nextParams);
  };

  const toggleSeat = (seat) => {
    if (seat.status === "BOOKED") {
      return;
    }

    setSelectedSeatIds((current) =>
      current.includes(seat.showSeatId)
        ? current.filter((seatId) => seatId !== seat.showSeatId)
        : [...current, seat.showSeatId]
    );
  };

  async function handleBooking() {
    if (!selectedShowtimeId || selectedSeatIds.length === 0) {
      return;
    }

    if (!isAuthenticated) {
      navigate(
        `/login?redirect=${encodeURIComponent(`/movies/${movieId}?date=${selectedDate}&city=${selectedCity}`)}`
      );
      return;
    }

    if (isDemoPayment) {
      if (!demoPayment.payerName.trim()) {
        setError("Enter a payer name to finish the demo payment.");
        return;
      }
      if (!/^\d{4}$/.test(demoPayment.pin)) {
        setError("Enter any 4-digit PIN to complete the demo payment.");
        return;
      }
    }

    try {
      setBooking(true);
      setError("");
      const reservation = await reservationApi.create(token, {
        showTimeId: selectedShowtimeId,
        seatIds: selectedSeatIds,
        paymentMethod,
      });
      setMessage(`Reservation confirmed with booking reference ${reservation.bookingReference}.`);
      setSelectedSeatIds([]);
      navigate("/reservations");
    } catch (nextError) {
      setError(nextError.message);
    } finally {
      setBooking(false);
    }
  }

  if (loading) {
    return <div className="empty-state">Loading movie details and showtimes...</div>;
  }

  if (!movie) {
    return <div className="empty-state">This movie could not be found.</div>;
  }

  return (
    <div className="stack-lg">
      <section className="detail-banner">
        <div className="detail-banner__poster-wrap">
          <div className="detail-banner__poster" style={{ backgroundImage: `url(${movie.posterUrl})` }} />
        </div>

        <div className="detail-banner__body">
          <span className="eyebrow">Now showing</span>
          <h1>{movie.title}</h1>
          <div className="detail-meta-row">
            <span>{movie.language}</span>
            <span>{movie.certificateRating}</span>
            <span>{movie.durationMinutes} min</span>
            <span>Release {movie.releaseDate}</span>
          </div>
          <p>{movie.description}</p>

          <div className="chip-row">
            {movie.genres.map((genre) => (
              <span className="chip" key={genre}>
                {genre.replace("_", " ")}
              </span>
            ))}
          </div>

          <div className="detail-banner__filters">
            <label className="field">
              <span>Date</span>
              <input
                type="date"
                value={selectedDate}
                onChange={(event) => updateQuery("date", event.target.value)}
              />
            </label>

            <label className="field">
              <span>City</span>
              <input
                placeholder="Filter by city"
                type="text"
                value={selectedCity}
                onChange={(event) => updateQuery("city", event.target.value)}
              />
            </label>
          </div>
        </div>
      </section>

      {message && <div className="banner banner--success">{message}</div>}
      {error && <div className="banner banner--error">{error}</div>}

      <div className="detail-layout">
        <div className="detail-layout__main">
          <section className="section-card">
            <div className="section-card__head">
              <div>
                <h2>Theatres and timings</h2>
                <p>Select a show to open the seat layout for booking.</p>
              </div>
            </div>

            {movie.showTimes.length === 0 ? (
              <div className="empty-state">No showtimes are available for this date and city yet.</div>
            ) : (
              <div className="showtime-grid">
                {movie.showTimes.map((showtime) => (
                  <button
                    className={`showtime-card ${
                      selectedShowtimeId === showtime.id ? "showtime-card--active" : ""
                    }`}
                    key={showtime.id}
                    onClick={() => {
                      setSelectedShowtimeId(showtime.id);
                      setSelectedSeatIds([]);
                    }}
                    type="button"
                  >
                    <div>
                      <strong>{showtime.theatreName}</strong>
                      <p>
                        {showtime.auditoriumName} | {showtime.theatreCity}
                      </p>
                    </div>
                    <div className="showtime-card__meta">
                      <strong>{formatTime(showtime.startsAt)}</strong>
                      <span>
                        {showtime.bookedSeats}/{showtime.totalSeats} booked
                      </span>
                    </div>
                  </button>
                ))}
              </div>
            )}
          </section>

          {selectedShowtime && seatLayout && (
            <section className="section-card">
              <div className="section-card__head">
                <div>
                  <h2>Select seats</h2>
                  <p>
                    {selectedShowtime.theatreName} | {selectedShowtime.auditoriumName} |{" "}
                    {new Date(selectedShowtime.startsAt).toLocaleString()}
                  </p>
                </div>
                <span className="section-card__meta">{seatLayout.availableSeats} seats available</span>
              </div>

              <SeatMap
                layout={seatLayout}
                onToggleSeat={toggleSeat}
                selectedSeatIds={selectedSeatIds}
              />
            </section>
          )}
        </div>

        {selectedShowtime && (
          <aside className="summary-card booking-sidebar">
            <span className="eyebrow">Booking summary</span>
            <h3>{movie.title}</h3>
            <p>{selectedShowtime.theatreName}</p>

            <div className="summary-list">
              <div>
                <span>Showtime</span>
                <strong>{new Date(selectedShowtime.startsAt).toLocaleString()}</strong>
              </div>
              <div>
                <span>Seats</span>
                <strong>
                  {selectedSeats.length
                    ? selectedSeats.map((seat) => seat.seatLabel).join(", ")
                    : "Select seats from the map"}
                </strong>
              </div>
              <div>
                <span>Payment mode</span>
                <select
                  value={paymentMethod}
                  onChange={(event) => setPaymentMethod(event.target.value)}
                >
                  {PAYMENT_OPTIONS.map((option) => (
                    <option key={option.value} value={option.value}>
                      {option.label}
                    </option>
                  ))}
                </select>
              </div>
              <div>
                <span>Total amount</span>
                <strong>INR {totalAmount.toFixed(2)}</strong>
              </div>
            </div>

            {isDemoPayment && (
              <div className="demo-payment-panel">
                <div className="demo-payment-panel__header">
                  <div>
                    <span className="eyebrow">Mock checkout</span>
                    <h4>Demo payment</h4>
                  </div>
                  <span className="demo-payment-panel__badge">No real charge</span>
                </div>

                <p>
                  Use the fake merchant <strong>CineHub Demo</strong> and confirm the payment to finish
                  your booking flow.
                </p>

                <div className="summary-list">
                  <div>
                    <span>Merchant</span>
                    <strong>CineHub Demo</strong>
                  </div>
                  <div>
                    <span>Demo UPI ID</span>
                    <strong>cinehub-demo@upi</strong>
                  </div>
                  <div>
                    <span>Amount</span>
                    <strong>INR {totalAmount.toFixed(2)}</strong>
                  </div>
                </div>

                <div className="form-grid form-grid--two">
                  <label className="field">
                    <span>Payer name</span>
                    <input
                      placeholder="Enter a display name"
                      type="text"
                      value={demoPayment.payerName}
                      onChange={(event) =>
                        setDemoPayment((current) => ({ ...current, payerName: event.target.value }))
                      }
                    />
                  </label>

                  <label className="field">
                    <span>Demo PIN</span>
                    <input
                      inputMode="numeric"
                      maxLength={4}
                      placeholder="Any 4 digits"
                      type="password"
                      value={demoPayment.pin}
                      onChange={(event) =>
                        setDemoPayment((current) => ({
                          ...current,
                          pin: event.target.value.replace(/\D/g, "").slice(0, 4),
                        }))
                      }
                    />
                  </label>
                </div>
              </div>
            )}

            <button
              className="button button--full"
              disabled={booking || selectedSeatIds.length === 0}
              onClick={handleBooking}
              type="button"
            >
              {booking
                ? "Processing booking..."
                : isDemoPayment
                  ? "Complete demo payment & book"
                  : "Book tickets"}
            </button>
          </aside>
        )}
      </div>
    </div>
  );
}
