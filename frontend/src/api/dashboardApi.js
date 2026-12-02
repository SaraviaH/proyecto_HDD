import { apiRequest } from './httpClient';

export function obtenerResumenDashboard() {
  return apiRequest('/api/dashboard/resumen');
}
