import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { authApi, toStoredAuth } from "../api/client";
import { useAuth } from "../context/AuthContext";

const initialForm = {
  firstName: "",
  lastName: "",
  email: "",
  password: "",
};

export default function SignupPage() {
  const navigate = useNavigate();
  const { signIn } = useAuth();
  const [form, setForm] = useState(initialForm);
  const [otp, setOtp] = useState("");
  const [verificationMode, setVerificationMode] = useState(false);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  async function handleRegister(event) {
    event.preventDefault();
    try {
      setLoading(true);
      setError("");
      const response = await authApi.register(form);
      setVerificationMode(true);
      setMessage(response.message);
    } catch (nextError) {
      setError(nextError.message);
    } finally {
      setLoading(false);
    }
  }

  async function handleVerify(event) {
    event.preventDefault();
    try {
      setLoading(true);
      setError("");
      const response = await authApi.verifyOtp({ email: form.email, otp });
      signIn(toStoredAuth(response));
      navigate("/", { replace: true });
    } catch (nextError) {
      setError(nextError.message);
    } finally {
      setLoading(false);
    }
  }

  async function handleResendOtp() {
    try {
      setLoading(true);
      setError("");
      const response = await authApi.resendOtp({ email: form.email });
      setMessage(response.message);
    } catch (nextError) {
      setError(nextError.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <section className="auth-layout">
      <div className="auth-card auth-card--wide">
        <span className="eyebrow">Create your CineHub account</span>
        <h1>Sign up once, then book shows, manage tickets, and track upcoming plans.</h1>

        {message && <div className="banner banner--success">{message}</div>}
        {error && <div className="banner banner--error">{error}</div>}

        {!verificationMode ? (
          <form className="form-grid form-grid--two" onSubmit={handleRegister}>
            <label className="field">
              <span>First name</span>
              <input
                type="text"
                value={form.firstName}
                onChange={(event) => setForm((current) => ({ ...current, firstName: event.target.value }))}
                required
              />
            </label>

            <label className="field">
              <span>Last name</span>
              <input
                type="text"
                value={form.lastName}
                onChange={(event) => setForm((current) => ({ ...current, lastName: event.target.value }))}
              />
            </label>

            <label className="field field--full">
              <span>Email</span>
              <input
                type="email"
                value={form.email}
                onChange={(event) => setForm((current) => ({ ...current, email: event.target.value }))}
                required
              />
            </label>

            <label className="field field--full">
              <span>Password</span>
              <input
                type="password"
                minLength="8"
                value={form.password}
                onChange={(event) => setForm((current) => ({ ...current, password: event.target.value }))}
                required
              />
            </label>

            <button className="button button--full field--full" disabled={loading} type="submit">
              {loading ? "Creating account..." : "Create account"}
            </button>
          </form>
        ) : (
          <form className="form-grid" onSubmit={handleVerify}>
            <label className="field">
              <span>Verification code</span>
              <input
                type="text"
                inputMode="numeric"
                pattern="\d{6}"
                placeholder="Enter the 6-digit OTP"
                value={otp}
                onChange={(event) => setOtp(event.target.value)}
                required
              />
            </label>

            <button className="button button--full" disabled={loading} type="submit">
              {loading ? "Verifying..." : "Verify and continue"}
            </button>

            <button className="button button--ghost button--full" disabled={loading} onClick={handleResendOtp} type="button">
              Resend OTP
            </button>
          </form>
        )}

        <p className="auth-helper">
          Already have an account? <Link to="/login">Log in</Link>
        </p>
      </div>
    </section>
  );
}
