import { apiRequest } from './httpClient';

export function listarAuditoria({ modulo = '', accion = '', page = 0, size = 15 } = {}) {
  const params = new URLSearchParams({ page: String(page), size: String(size) });
  if (modulo) params.set('modulo', modulo);
  if (accion) params.set('accion', accion);
  return apiRequest(`/api/auditoria?${params.toString()}`);
}
