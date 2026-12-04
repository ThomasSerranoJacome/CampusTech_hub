// Configuración global del cliente web.
// Cambia API_BASE_URL si el backend corre en otro host o puerto.
export const API_BASE_URL = 'http://localhost:8080';

// Cada cuánto se refrescan los cupos del catálogo (ms).
export const REFRESH_INTERVAL_MS = 30000;

export const STORAGE_KEYS = {
  token: 'campustech.token',
  user: 'campustech.user',
};

export const WORKSHOP_STATUSES = ['PROGRAMADO', 'EN_CURSO', 'FINALIZADO', 'CANCELADO'];

export const STATUS_LABELS = {
  PROGRAMADO: 'Programado',
  EN_CURSO: 'En curso',
  FINALIZADO: 'Finalizado',
  CANCELADO: 'Cancelado',
};

export const CATEGORIES = [
  'Spring Boot',
  'Bases de Datos',
  'Frontend',
  'Backend',
  'DevOps',
  'Seguridad',
  'Testing',
];
