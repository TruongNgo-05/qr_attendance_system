import React, { createContext, useContext, useState, useEffect } from "react";
import { authApi } from "../services/api";
const AuthContext = createContext(null);
export function AuthProvider({ children }) {
  const [user, setUser] = useState(null),
    [loading, setLoading] = useState(true);
  useEffect(() => {
    localStorage.removeItem("current_user");
    localStorage.removeItem("access_token");
    const expire = () => setUser(null);
    window.addEventListener("auth-expired", expire);
    if (sessionStorage.getItem("access_token"))
      authApi
        .getMe()
        .then(setUser)
        .catch(() => sessionStorage.removeItem("access_token"))
        .finally(() => setLoading(false));
    else setLoading(false);
    return () => window.removeEventListener("auth-expired", expire);
  }, []);
  async function loginWithIdentifierAndOtp(identifier, otpCode) {
    const r = await authApi.verifyOtp(identifier, otpCode);
    sessionStorage.setItem("access_token", r.accessToken);
    setUser(r.user);
    return r.user;
  }
  function logout() {
    sessionStorage.removeItem("access_token");
    setUser(null);
  }
  return (
    <AuthContext.Provider
      value={{
        user,
        loading,
        logout,
        isAdmin: user?.role === "ADMIN",
        isEmployee: user?.role === "EMPLOYEE",
        loginWithIdentifierAndOtp,
        loginWithPhoneAndOtp: loginWithIdentifierAndOtp,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}
export function useAuth() {
  const c = useContext(AuthContext);
  if (!c) throw new Error("Thiếu AuthProvider");
  return c;
}
