import { createContext, useContext, useState } from "react";
import { clearStoredAuth, loadStoredAuth, persistAuth } from "../api/client";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [auth, setAuth] = useState(() => loadStoredAuth());

  const signIn = (nextAuth) => {
    persistAuth(nextAuth);
    setAuth(nextAuth);
  };

  const signOut = () => {
    clearStoredAuth();
    setAuth(null);
  };

  const value = {
    auth,
    token: auth?.accessToken ?? null,
    user: auth?.user ?? null,
    isAuthenticated: Boolean(auth?.accessToken),
    isAdmin: auth?.user?.role === "ROLE_ADMIN",
    signIn,
    signOut,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error("useAuth must be used within an AuthProvider");
  }
  return context;
}

