const BASE_URL = import.meta.env.VITE_API_BASE_URL || '';
const SESSION_KEY = 'sga_session';

export function getStoredSession() {
  try {
    const raw = sessionStorage.getItem(SESSION_KEY);
    return raw ? JSON.parse(raw) : null;
  } catch {
    return null;
  }
}

export function saveSession(session) {
  sessionStorage.setItem(SESSION_KEY, JSON.stringify(session));
}

export function clearSession() {
  sessionStorage.removeItem(SESSION_KEY);
}

export class ApiError extends Error {
  constructor(message, status, details = null) {
    super(message);
    this.status = status;
    this.details = details;
  }
}

export async function apiRequest(path, options = {}) {
  const session = getStoredSession();
  const headers = {
    Accept: 'application/json',
    ...(options.body ? { 'Content-Type': 'application/json' } : {}),
    ...(session?.token ? { Authorization: `Bearer ${session.token}` } : {}),
    ...options.headers,
  };

  const response = await fetch(`${BASE_URL}${path}`, {
    ...options,
    headers,
    body: options.body ? JSON.stringify(options.body) : undefined,
  });

  if (response.status === 204) {
    return null;
  }

  let data = null;
  try {
    data = await response.json();
  } catch {
    data = null;
  }

  if (!response.ok) {
    if (response.status === 401 && path !== '/api/auth/login') {
      clearSession();
      window.dispatchEvent(new Event('sga:unauthorized'));
    }
    const detallesTexto = data?.detalles
      ? Object.values(data.detalles).join(' | ')
      : null;
    const mensaje = detallesTexto
      ? `${data.mensaje}: ${detallesTexto}`
      : data?.mensaje || `Error HTTP ${response.status}`;
    throw new ApiError(mensaje, response.status, data?.detalles || null);
  }

  return data;
}
