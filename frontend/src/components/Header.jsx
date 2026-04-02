import { useEffect, useState } from "react";
import { NavLink, useLocation, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

function todayString() {
  return new Date().toISOString().slice(0, 10);
}

export default function Header() {
  const navigate = useNavigate();
  const location = useLocation();
  const { user, isAuthenticated, isAdmin, signOut } = useAuth();
  const [searchValue, setSearchValue] = useState("");

  useEffect(() => {
    const params = new URLSearchParams(location.search);
    setSearchValue(params.get("search") || "");
  }, [location.search]);

  const currentCity = new URLSearchParams(location.search).get("city") || "All Cities";

  const handleSearchSubmit = (event) => {
    event.preventDefault();

    const nextParams =
      location.pathname === "/" ? new URLSearchParams(location.search) : new URLSearchParams();

    if (searchValue.trim()) {
      nextParams.set("search", searchValue.trim());
    } else {
      nextParams.delete("search");
    }

    if (!nextParams.get("date")) {
      nextParams.set("date", todayString());
    }

    navigate(`/?${nextParams.toString()}`);
  };

  return (
    <header className="header-shell">
      <div className="header-shell__top">
        <div className="header-shell__brand-row">
          <NavLink className="brand" to="/">
            <span className="brand__mark">C</span>
            <span className="brand__copy">
              <strong>CineHub</strong>
              <small>Movie tickets and reservations</small>
            </span>
          </NavLink>

          <form className="header-search" onSubmit={handleSearchSubmit}>
            <input
              aria-label="Search movies or genres"
              placeholder="Search for Movies, Genres or Theatres"
              type="search"
              value={searchValue}
              onChange={(event) => setSearchValue(event.target.value)}
            />
            <button className="button button--search" type="submit">
              Search
            </button>
          </form>
        </div>

        <div className="header-shell__actions">
          <div className="header-location">
            <span className="header-location__label">Location</span>
            <strong>{currentCity}</strong>
          </div>

          {isAuthenticated ? (
            <>
              <div className="user-pill">
                <span>{user.firstName}</span>
                <small>{user.role === "ROLE_ADMIN" ? "Admin" : "Moviegoer"}</small>
              </div>
              <button
                className="button button--ghost"
                onClick={() => {
                  signOut();
                  navigate("/");
                }}
                type="button"
              >
                Log out
              </button>
            </>
          ) : (
            <>
              <NavLink className="button button--ghost" to="/login">
                Sign in
              </NavLink>
              <NavLink className="button" to="/signup">
                Sign up
              </NavLink>
            </>
          )}
        </div>
      </div>

      <div className="header-shell__bottom">
        <nav className="header-tabs">
          <NavLink end to="/">
            Movies
          </NavLink>
          <a href="/#cinemas">Cinemas</a>
          {isAuthenticated && <NavLink to="/reservations">My Tickets</NavLink>}
          {isAdmin && <NavLink to="/admin">Dashboard</NavLink>}
        </nav>

        <div className="header-meta-links">
          <span>Live seat status</span>
          <span>Simple checkout</span>
          <span>Instant ticket view</span>
        </div>
      </div>
    </header>
  );
}
