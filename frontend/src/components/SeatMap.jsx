export default function SeatMap({ layout, selectedSeatIds, onToggleSeat }) {
  if (!layout) {
    return null;
  }

  return (
    <div className="seat-map">
      <div className="seat-map__legend">
        <span className="legend-item">
          <i className="seat seat--mini" /> Available
        </span>
        <span className="legend-item">
          <i className="seat seat--mini seat--selected" /> Selected
        </span>
        <span className="legend-item">
          <i className="seat seat--mini seat--booked" /> Booked
        </span>
        <span className="legend-item">
          <i className="seat seat--mini seat--premium" /> Premium
        </span>
      </div>

      <div className="screen">Screen this way</div>

      <div className="seat-grid">
        {layout.rows.map((row) => (
          <div className="seat-row" key={row.rowLabel}>
            <span className="seat-row__label">{row.rowLabel}</span>
            <div className="seat-row__seats">
              {row.seats.map((seat) => {
                const isSelected = selectedSeatIds.includes(seat.showSeatId);
                const className = [
                  "seat",
                  seat.status === "BOOKED" ? "seat--booked" : "",
                  seat.seatType === "PREMIUM" ? "seat--premium" : "",
                  seat.seatType === "RECLINER" ? "seat--recliner" : "",
                  isSelected ? "seat--selected" : "",
                ]
                  .filter(Boolean)
                  .join(" ");

                return (
                  <button
                    className={className}
                    disabled={seat.status === "BOOKED"}
                    key={seat.showSeatId}
                    onClick={() => onToggleSeat(seat)}
                    type="button"
                  >
                    {seat.seatLabel}
                  </button>
                );
              })}
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
