// Gestión de usuarios (solo ADMIN): registro interno vía POST /api/users.
// No existe registro público: solo un administrador autenticado crea cuentas.
import { UsersApi } from './api.js';
import {
  escapeHtml, toast, showApiError, setLoading, applyFieldErrors, clearFieldErrors, watchFieldErrors,
} from './ui.js';

const form = document.getElementById('user-form');
const createdList = document.getElementById('created-users');

function renderCreated(user) {
  createdList.querySelector('.empty')?.remove();
  const role = String(user.role ?? user.rol ?? '').replace(/^ROLE_/, '');
  createdList.insertAdjacentHTML('afterbegin', `
    <li class="list__item">
      <div><strong>${escapeHtml(user.name ?? user.nombre)}</strong><br><span class="muted">${escapeHtml(user.email)}</span></div>
      <span class="role-pill role-pill--${escapeHtml(role.toLowerCase())}">${escapeHtml(role)}</span>
    </li>`);
}

function validateUser(data) {
  const errors = {};
  if (!data.name) errors.name = 'El nombre es obligatorio.';
  if (!data.email) errors.email = 'El correo es obligatorio.';
  else if (!form.email.checkValidity()) errors.email = 'El correo no tiene un formato válido.';
  if (!data.password) errors.password = 'La contraseña es obligatoria.';
  else if (data.password.length < 6) errors.password = 'Debe tener al menos 6 caracteres.';
  return errors;
}

export function initUsers() {
  createdList.innerHTML = '<li class="empty">Los usuarios que registres aparecerán aquí.</li>';
  watchFieldErrors(form);

  form.addEventListener('submit', async (e) => {
    e.preventDefault();
    clearFieldErrors(form);
    const data = Object.fromEntries(new FormData(form));
    data.name = data.name.trim();
    data.email = data.email.trim().toLowerCase();

    const errors = validateUser(data);
    if (Object.keys(errors).length) return applyFieldErrors(form, errors);

    const button = form.querySelector('button[type="submit"]');
    setLoading(button, true, 'Creando…');
    try {
      const created = await UsersApi.create(data);
      renderCreated(created ?? data);
      toast(`Usuario ${data.email} creado con rol ${data.role}.`, 'success');
      form.reset();
      form.name.focus();
    } catch (error) {
      showApiError(error, form); // 409 si el correo ya existe, 400 si falla una validación
    } finally {
      setLoading(button, false);
    }
  });
}
