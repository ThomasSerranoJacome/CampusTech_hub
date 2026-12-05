// Vista de inicio de sesión: consume POST /api/auth/login.
import { AuthApi } from './api.js';
import { saveSession, isAuthenticated } from './auth.js';
import { setLoading, applyFieldErrors, clearFieldErrors, watchFieldErrors } from './ui.js';

if (isAuthenticated()) window.location.replace('app.html');

const form = document.getElementById('login-form');
const alertBox = document.getElementById('login-alert');
const toggle = document.getElementById('toggle-password');

const REASONS = {
  expired: ['Tu sesión expiró. Vuelve a iniciar sesión.', 'warning'],
  logout: ['Cerraste sesión correctamente.', 'info'],
};

function showAlert(message, type = 'error') {
  alertBox.textContent = message;
  alertBox.className = `alert alert--${type}`;
  alertBox.hidden = false;
}

const reason = new URLSearchParams(window.location.search).get('reason');
if (REASONS[reason]) showAlert(...REASONS[reason]);
// Se limpia el parámetro para que el aviso no reaparezca al recargar.
if (reason) history.replaceState(null, '', window.location.pathname);

toggle.addEventListener('click', () => {
  const visible = form.password.type === 'text';
  form.password.type = visible ? 'password' : 'text';
  toggle.textContent = visible ? 'Mostrar' : 'Ocultar';
  toggle.setAttribute('aria-pressed', String(!visible));
  toggle.setAttribute('aria-label', visible ? 'Mostrar contraseña' : 'Ocultar contraseña');
});

watchFieldErrors(form);

form.addEventListener('submit', async (e) => {
  e.preventDefault();
  alertBox.hidden = true;
  clearFieldErrors(form);

  const email = form.email.value.trim();
  const password = form.password.value;
  const errors = {};
  if (!email) errors.email = 'Ingresa tu correo.';
  else if (!form.email.checkValidity()) errors.email = 'El correo no tiene un formato válido.';
  if (!password) errors.password = 'Ingresa tu contraseña.';
  if (Object.keys(errors).length) return applyFieldErrors(form, errors);

  const button = form.querySelector('button[type="submit"]');
  setLoading(button, true, 'Validando…');
  try {
    const response = await AuthApi.login(email, password);
    saveSession(response);
    window.location.replace('app.html');
  } catch (error) {
    // Se muestra el mensaje exacto enviado por el backend.
    showAlert(error.message);
    applyFieldErrors(form, error.fieldErrors);
    form.password.select();
  } finally {
    setLoading(button, false);
  }
});
