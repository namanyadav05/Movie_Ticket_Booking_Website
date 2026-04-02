import { useEffect, useMemo, useState } from "react";
import { reservationApi } from "../api/client";
import { useAuth } from "../context/AuthContext";

function isUpcoming(startsAt) {
  return new Date(startsAt).getTime() > Date.now();
}

export default function ReservationsPage() {
  const { token } = useAuth();
  const [reservations, setReservations] = useState([]);
  const [ticket, setTicket] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");

  async function loadReservations() {
    try {
      setLoading(true);
      setError("");
      const data = await reservationApi.getMine(token);
      setReservations(data);
    } catch (nextError) {
      setError(nextError.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadReservations();
  }, [token]);

  async function handleCancel(reservationId) {
    try {
      setError("");
      setMessage("");
      await reservationApi.cancel(token, reservationId);
      setMessage("Reservation cancelled and seats released.");
      await loadReservations();
    } catch (nextError) {
      setError(nextError.message);
    }
  }

  async function handleViewTicket(reservationId) {
    try {
      setError("");
      const response = await reservationApi.getTicket(token, reservationId);
      setTicket(response);
    } catch (nextError) {
      setError(nextError.message);
    }
  }

  const upcomingCount = useMemo(
    () =>
      reservations.filter(
        (reservation) => reservation.status === "BOOKED" && isUpcoming(reservation.startsAt)
      ).length,
    [reservations]
  );

  return (
    <div className="stack-lg">
      <section className="section-heading">
        <div>
          <span className="eyebrow">My reservations</span>
          <h1>Your tickets and booking history</h1>
        </div>
        <p>{upcomingCount} upcoming tickets ready for showtime.</p>
      </section>

      {message && <div className="banner banner--success">{message}</div>}
      {error && <div className="banner banner--error">{error}</div>}

      {loading ? (
        <div className="empty-state">Loading your reservations...</div>
      ) : reservations.length === 0 ? (
        <div className="empty-state">You have not booked any tickets yet.</div>
      ) : (
        <section className="reservation-grid">
          {reservations.map((reservation) => {
            const canCancel =
              reservation.status === "BOOKED" && isUpcoming(reservation.startsAt);

            return (
              <article className="reservation-card" key={reservation.id}>
                <div
                  className="reservation-card__poster"
                  style={{ backgroundImage: `url(${reservation.posterUrl})` }}
                />

                <div className="reservation-card__body">
                  <div className="reservation-card__header">
                    <div>
                      <h3>{reservation.movieTitle}</h3>
                      <p>
                        {reservation.theatreName} | {reservation.auditoriumName}
                      </p>
                    </div>
                    <span className={`status-pill status-pill--${reservation.status.toLowerCase()}`}>
                      {reservation.status}
                    </span>
                  </div>

                  <div className="summary-list">
                    <div>
                      <span>Showtime</span>
                      <strong>{new Date(reservation.startsAt).toLocaleString()}</strong>
                    </div>
                    <div>
                      <span>Seats</span>
                      <strong>{reservation.seats.join(", ")}</strong>
                    </div>
                    <div>
                      <span>Payment</span>
                      <strong>
                        {reservation.paymentMethod} | {reservation.paymentStatus}
                      </strong>
                    </div>
                    <div>
                      <span>Booking reference</span>
                      <strong>{reservation.bookingReference}</strong>
                    </div>
                    <div>
                      <span>Total</span>
                      <strong>INR {Number(reservation.totalAmount).toFixed(2)}</strong>
                    </div>
                  </div>

                  <div className="card-actions">
                    <button
                      className="button button--ghost"
                      onClick={() => handleViewTicket(reservation.id)}
                      type="button"
                    >
                      View ticket
                    </button>

                    {canCancel && (
                      <button
                        className="button button--danger"
                        onClick={() => handleCancel(reservation.id)}
                        type="button"
                      >
                        Cancel booking
                      </button>
                    )}
                  </div>
                </div>
              </article>
            );
          })}
        </section>
      )}

      {ticket && (
        <section className="ticket-panel">
          <div className="ticket-panel__header">
            <div>
              <span className="eyebrow">Digital ticket</span>
              <h2>{ticket.movieTitle}</h2>
            </div>
            <button className="button button--ghost" onClick={() => setTicket(null)} type="button">
              Close
            </button>
          </div>

          <div className="ticket-card">
            <div className="ticket-card__main">
              <div className="summary-list">
                <div>
                  <span>Theatre</span>
                  <strong>{ticket.theatreName}</strong>
                </div>
                <div>
                  <span>Address</span>
                  <strong>{ticket.theatreAddress}</strong>
                </div>
                <div>
                  <span>Auditorium</span>
                  <strong>{ticket.auditoriumName}</strong>
                </div>
                <div>
                  <span>Showtime</span>
                  <strong>{new Date(ticket.startsAt).toLocaleString()}</strong>
                </div>
                <div>
                  <span>Seats</span>
                  <strong>{ticket.seats.join(", ")}</strong>
                </div>
                <div>
                  <span>Total paid</span>
                  <strong>INR {Number(ticket.totalAmount).toFixed(2)}</strong>
                </div>
                <div>
                  <span>Payment</span>
                  <strong>
                    {ticket.paymentMethod} | {ticket.paymentStatus}
                  </strong>
                </div>
              </div>
            </div>

            <div className="ticket-card__stub">
              <span>Booking ref</span>
              <strong>{ticket.bookingReference}</strong>
              <span>Ticket code</span>
              <strong>{ticket.ticketCode}</strong>
              <div className="ticket-qr">
                {ticket.qrCodeDataUrl ? (
                  <img alt="Movie ticket QR code" src={ticket.qrCodeDataUrl} />
                ) : (
                  <div className="ticket-qr__placeholder">QR preview unavailable</div>
                )}
                <div className="ticket-qr__value">{ticket.qrValue}</div>
              </div>
            </div>
          </div>
        </section>
      )}
    </div>
  );
}
