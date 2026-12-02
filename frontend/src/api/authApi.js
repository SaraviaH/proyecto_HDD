import { apiRequest } from './httpClient';

export function loginRequest(username, password) {
  return apiRequest('/api/auth/login', {
    method: 'POST',
    body: { username, password },
  });
}
