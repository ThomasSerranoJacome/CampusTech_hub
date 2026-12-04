// Ciclo de vida de la sesión: guardar, leer, validar y limpiar el JWT en localStorage.
import { STORAGE_KEYS } from './config.js';

export function saveSession(loginResponse) {
  const role = String(loginResponse.role ?? loginResponse.rol ?? '')
    .toUpperCase()
    .replace(/^ROLE_/, '');

  localStorage.setItem(STORAGE_KEYS.token, loginResponse.token);
  localStorage.setItem(
    STORAGE_KEYS.user,
    JSON.stringify({
      name: loginResponse.name ?? loginResponse.nombre ?? loginResponse.email,
      email: loginResponse.email,
      role,
      tokenType: loginResponse.type ?? loginResponse.tokenType ?? 'Bearer',
    }),
  );
}

export function getToken() {
  return localStorage.getItem(STORAGE_KEYS.token);
}

export function getUser() {
  try {
    return JSON.parse(localStorage.getItem(STORAGE_KEYS.user));
  } catch {
    return null;
  }
}

// Lee el payload del JWT (sin verificar la firma: eso lo hace el backend)
// solo para conocer la fecha de expiración (claim "exp").
function decodeJwtPayload(token) {
  try {
    const part = token.split('.')[1];
    if (!part) return null;
    const base64 = part.replace(/-/g, '+').replace(/_/g, '/');
    const padded = base64.padEnd(Math.ceil(base64.length / 4) * 4, '=');
    const bytes = Uint8Array.from(atob(padded), (c) => c.charCodeAt(0));
    return JSON.parse(new TextDecoder().decode(bytes));
  } catch {
    return null;
  }
}

export function getTokenExpiry() {
  const token = getToken();
  const payload = token ? decodeJwtPayload(token) : null;
  return payload?.exp ? payload.exp * 1000 : null;
}

export function isTokenExpired() {
  const expiry = getTokenExpiry();
  return expiry !== null && expiry <= Date.now();
}

export function isAuthenticated() {
  return Boolean(getToken() && getUser()) && !isTokenExpired();
}

export function isAdmin() {
  return getUser()?.role === 'ADMIN';
}

export function clearSession() {
  localStorage.removeItem(STORAGE_KEYS.token);
  localStorage.removeItem(STORAGE_KEYS.user);
}

export function logout(reason) {
  clearSession();
  const query = reason ? `?reason=${encodeURIComponent(reason)}` : '';
  window.location.replace(`index.html${query}`);
}

// Cierra la sesión automáticamente cuando el token llegue a su expiración.
export function watchTokenExpiry() {
  const expiry = getTokenExpiry();
  if (!expiry) return;
  const remaining = expiry - Date.now();
  if (remaining <= 0) return logout('expired');
  setTimeout(() => logout('expired'), Math.min(remaining, 2 ** 31 - 1));
}
