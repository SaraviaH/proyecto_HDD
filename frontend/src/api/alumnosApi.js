import { apiRequest } from './httpClient';

export function listarAlumnos({ termino = '', carrera = '', estado = '', page = 0, size = 10 } = {}) {
  const params = new URLSearchParams({ page: String(page), size: String(size) });
  if (termino.trim()) params.set('termino', termino.trim());
  if (carrera.trim()) params.set('carrera', carrera.trim());
  if (estado) params.set('estado', estado);
  return apiRequest(`/api/alumnos?${params.toString()}`);
}

export function crearAlumno(payload) {
  return apiRequest('/api/alumnos', { method: 'POST', body: payload });
}

export function actualizarAlumno(id, payload) {
  return apiRequest(`/api/alumnos/${id}`, { method: 'PUT', body: payload });
}

export function desactivarAlumno(id) {
  return apiRequest(`/api/alumnos/${id}/desactivar`, { method: 'PATCH' });
}

export function eliminarAlumno(id) {
  return apiRequest(`/api/alumnos/${id}`, { method: 'DELETE' });
}
