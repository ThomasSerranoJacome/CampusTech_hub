// Cliente HTTP centralizado: todas las llamadas fetch pasan por aquí.
// Siempre envía Content-Type: application/json y Authorization: Bearer <token>.
import { API_BASE_URL } from './config.js';
import { getToken, logout } from './auth.js';

export class ApiError extends Error {
  constructor(status, message, body, fieldErrors = {}) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.body = body;
    this.fieldErrors = fieldErrors; // { campo: 'mensaje' } para errores 400 de validación
  }
}

const DEFAULT_MESSAGES = {
  400: 'Los datos enviados no son válidos.',
  401: 'Tu sesión no es válida o expiró. Inicia sesión de nuevo.',
  403: 'No tienes permisos para realizar esta acción.',
  404: 'El recurso solicitado no existe.',
  409: 'La operación entra en conflicto con una regla del sistema.',
  500: 'Ocurrió un error interno en el servidor.',
};

// Acepta los formatos más comunes de errores de validación:
// { errors: { campo: msg } }  o  { errors: [{ field, message }] }
function extractFieldErrors(body) {
  const details = body?.errors ?? body?.fieldErrors ?? body?.details;
  if (!details || typeof details !== 'object') return {};
  if (Array.isArray(details)) {
    return Object.fromEntries(
      details
        .filter((d) => d && typeof d === 'object' && d.field)
        .map((d) => [d.field, d.message ?? d.defaultMessage ?? 'Valor inválido']),
    );
  }
  return { ...details };
}

// Extrae el mensaje del ErrorResponse estándar del backend
// ({ timestamp, status, error, message, path }).
function extractMessage(body, status) {
  if (!body) return DEFAULT_MESSAGES[status] ?? `Error ${status}`;
  if (typeof body === 'string') return body;
  return body.message || body.error || DEFAULT_MESSAGES[status] || `Error ${status}`;
}

/**
 * @param {string} path  Ruta relativa, ej. "/api/workshops"
 * @param {object} opts  { method, body, auth }  auth=false para el login
 */
export async function apiFetch(path, { method = 'GET', body, auth = true } = {}) {
  const headers = { 'Content-Type': 'application/json', Accept: 'application/json' };
  const token = getToken();
  if (auth && token) headers.Authorization = `Bearer ${token}`;

  let response;
  try {
    response = await fetch(`${API_BASE_URL}${path}`, {
      method,
      headers,
      body: body !== undefined ? JSON.stringify(body) : undefined,
    });
  } catch {
    throw new ApiError(0, 'No se pudo conectar con el servidor. Verifica que el backend esté en ejecución y que CORS permita este origen.');
  }

  if (response.status === 204) return null;

  const text = await response.text();
  let data = null;
  if (text) {
    try {
      data = JSON.parse(text);
    } catch {
      data = text;
    }
  }

  if (!response.ok) {
    // Token vencido o inválido en una ruta protegida: se limpia la sesión.
    if (response.status === 401 && auth) logout('expired');
    throw new ApiError(response.status, extractMessage(data, response.status), data, extractFieldErrors(data));
  }

  return data;
}

// ---- Endpoints ---------------------------------------------------------

export const AuthApi = {
  login: (email, password) => apiFetch('/api/auth/login', { method: 'POST', body: { email, password }, auth: false }),
};

export const UsersApi = {
  create: (user) => apiFetch('/api/users', { method: 'POST', body: user }),
};

export const WorkshopsApi = {
  occupancy: () => apiFetch('/api/workshops/occupancy'),
  list: ({ status, category } = {}) => {
    const params = new URLSearchParams();
    if (status) params.set('status', status);
    if (category) params.set('category', category);
    const qs = params.toString();
    return apiFetch(`/api/workshops${qs ? `?${qs}` : ''}`);
  },
  get: (id) => apiFetch(`/api/workshops/${id}`),
  delete: (id) => apiFetch(`/api/workshops/${id}`, { method: 'DELETE' }),
  create: (payload) => apiFetch('/api/workshops', { method: 'POST', body: payload }),
  update: (id, payload) => apiFetch(`/api/workshops/${id}`, { method: 'PUT', body: payload }),
  changeStatus: (id, status) => apiFetch(`/api/workshops/${id}/status`, { method: 'PATCH', body: { status } }),
  duplicate: (id, dateTime) => apiFetch(`/api/workshops/${id}/duplicate`, { method: 'POST', body: { dateTime } }),
  enrollments: (id) => apiFetch(`/api/workshops/${id}/enrollments`),
  enroll: (id) => apiFetch(`/api/workshops/${id}/enroll`, { method: 'POST' }),
  cancelEnrollment: (id) => apiFetch(`/api/workshops/${id}/enroll`, { method: 'DELETE' }),
};

export const EnrollmentsApi = {
  my: () => apiFetch('/api/enrollments/my'),
};
