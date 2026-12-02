import { createContext, useContext, useEffect, useState } from 'react';
import { loginRequest } from '../api/authApi';
import { clearSession, getStoredSession, saveSession } from '../api/httpClient';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [session, setSession] = useState(() => getStoredSession());

  useEffect(() => {
    const handleUnauthorized = () => setSession(null);
    window.addEventListener('sga:unauthorized', handleUnauthorized);
    return () => window.removeEventListener('sga:unauthorized', handleUnauthorized);
  }, []);

  async function login(username, password) {
    const data = await loginRequest(username, password);
    const nextSession = {
      token: data.token,
      usuarioId: data.usuarioId,
      username: data.username,
      nombreCompleto: data.nombreCompleto,
      rol: data.rol,
    };
    saveSession(nextSession);
    setSession(nextSession);
    return nextSession;
  }

  function logout() {
    clearSession();
    setSession(null);
  }

  const value = {
    session,
    isAuthenticated: Boolean(session?.token),
    isAdmin: session?.rol === 'ADMIN',
    login,
    logout,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error('useAuth debe usarse dentro de AuthProvider');
  }
  return ctx;
}
