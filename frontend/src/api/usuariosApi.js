import { apiRequest } from './httpClient';

export function listarUsuarios({ activo = '', page = 0, size = 10 } = {}) {
  const params = new URLSearchParams({ page: String(page), size: String(size) });
  if (activo !== '') params.set('activo', String(activo));
  return apiRequest(`/api/usuarios?${params.toString()}`);
}

export function crearUsuario(payload) {
  return apiRequest('/api/usuarios', { method: 'POST', body: payload });
}

export function actualizarUsuario(id, payload) {
  return apiRequest(`/api/usuarios/${id}`, { method: 'PUT', body: payload });
}

export function desactivarUsuario(id) {
  return apiRequest(`/api/usuarios/${id}/desactivar`, { method: 'PATCH' });
}

export function activarUsuario(id) {
  return apiRequest(`/api/usuarios/${id}/activar`, { method: 'PATCH' });
}
