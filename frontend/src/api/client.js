const API_BASE_URL =
  import.meta.env.VITE_API_BASE_URL?.replace(/\/$/, "") || "http://localhost:8080";

const STORAGE_KEY = "cinehub-auth";

function buildQuery(params = {}) {
  const search = new URLSearchParams();
  Object.entries(params).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== "") {
      search.append(key, value);
    }
  });
  return search.toString() ? `?${search.toString()}` : "";
}

async function request(path, options = {}) {
  const { token, body, headers, ...rest } = options;

  const response = await fetch(`${API_BASE_URL}${path}`, {
    ...rest,
    headers: {
      ...(body ? { "Content-Type": "application/json" } : {}),
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...headers,
    },
    body: body ? JSON.stringify(body) : undefined,
  });

  const payload = response.status === 204 ? null : await response.json().catch(() => null);
  if (!response.ok) {
    const message =
      payload?.error ||
      payload?.message ||
      (payload?.fields ? Object.values(payload.fields)[0] : null) ||
      "Something went wrong";
    throw new Error(message);
  }

  return payload;
}

export function loadStoredAuth() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    return raw ? JSON.parse(raw) : null;
  } catch {
    return null;
  }
}

export function persistAuth(auth) {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(auth));
}

export function clearStoredAuth() {
  localStorage.removeItem(STORAGE_KEY);
}

export function toStoredAuth(response) {
  return {
    accessToken: response.accessToken,
    tokenType: response.tokenType,
    user: {
      id: response.userId,
      firstName: response.firstName,
      lastName: response.lastName,
      email: response.email,
      role: response.role,
    },
  };
}

export const authApi = {
  register: (payload) => request("/api/v1/auth/register", { method: "POST", body: payload }),
  verifyOtp: (payload) => request("/api/v1/auth/verify-otp", { method: "POST", body: payload }),
  resendOtp: (payload) => request("/api/v1/auth/resend-otp", { method: "POST", body: payload }),
  login: (payload) => request("/api/v1/auth/login", { method: "POST", body: payload }),
};

export const catalogApi = {
  getMovies: (params) => request(`/api/v1/public/movies${buildQuery(params)}`),
  getMovie: (movieId, params) =>
    request(`/api/v1/public/movies/${movieId}${buildQuery(params)}`),
  getShowtimes: (movieId, params) =>
    request(`/api/v1/public/movies/${movieId}/showtimes${buildQuery(params)}`),
  getSeatLayout: (showTimeId) => request(`/api/v1/public/showtimes/${showTimeId}/seats`),
  getTheatres: (params) => request(`/api/v1/public/theatres${buildQuery(params)}`),
  getCities: () => request("/api/v1/public/cities"),
};

export const reservationApi = {
  create: (token, payload) =>
    request("/api/v1/reservations", { method: "POST", body: payload, token }),
  getMine: (token) => request("/api/v1/reservations/me", { token }),
  cancel: (token, reservationId) =>
    request(`/api/v1/reservations/${reservationId}`, { method: "DELETE", token }),
  getTicket: (token, reservationId) =>
    request(`/api/v1/reservations/${reservationId}/ticket`, { token }),
};

export const adminApi = {
  getDashboard: (token) => request("/api/v1/admin/reports/dashboard", { token }),
  getMovieRevenue: (token) => request("/api/v1/admin/reports/movies", { token }),
  getShowtimeReport: (token) => request("/api/v1/admin/reports/showtimes", { token }),
  getUsers: (token) => request("/api/v1/admin/users", { token }),
  updateUserRole: (token, userId, role) =>
    request(`/api/v1/admin/users/${userId}/role`, {
      method: "PATCH",
      body: { role },
      token,
    }),
  getReservations: (token) => request("/api/v1/admin/reservations", { token }),
  getMovies: (token) => request("/api/v1/admin/movies", { token }),
  createMovie: (token, payload) =>
    request("/api/v1/admin/movies", { method: "POST", body: payload, token }),
  updateMovie: (token, movieId, payload) =>
    request(`/api/v1/admin/movies/${movieId}`, { method: "PUT", body: payload, token }),
  deleteMovie: (token, movieId) =>
    request(`/api/v1/admin/movies/${movieId}`, { method: "DELETE", token }),
  getTheatres: (token) => request("/api/v1/admin/theatres", { token }),
  createTheatre: (token, payload) =>
    request("/api/v1/admin/theatres", { method: "POST", body: payload, token }),
  updateTheatre: (token, theatreId, payload) =>
    request(`/api/v1/admin/theatres/${theatreId}`, {
      method: "PUT",
      body: payload,
      token,
    }),
  deleteTheatre: (token, theatreId) =>
    request(`/api/v1/admin/theatres/${theatreId}`, { method: "DELETE", token }),
  getShowtimes: (token, params) =>
    request(`/api/v1/admin/showtimes${buildQuery(params)}`, { token }),
  createShowtime: (token, payload) =>
    request("/api/v1/admin/showtimes", { method: "POST", body: payload, token }),
  updateShowtime: (token, showtimeId, payload) =>
    request(`/api/v1/admin/showtimes/${showtimeId}`, {
      method: "PUT",
      body: payload,
      token,
    }),
  deleteShowtime: (token, showtimeId) =>
    request(`/api/v1/admin/showtimes/${showtimeId}`, { method: "DELETE", token }),
};
