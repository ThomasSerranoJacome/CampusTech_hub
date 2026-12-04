// Utilidades de interfaz: alertas, modales, diálogos, errores de formulario y formato.
import { STATUS_LABELS } from './config.js';

export function escapeHtml(value) {
  return String(value ?? '')
    .replaceAll('&', '&amp;')
    .replaceAll('<', '&lt;')
    .replaceAll('>', '&gt;')
    .replaceAll('"', '&quot;')
    .replaceAll("'", '&#39;');
}

export function formatDateTime(value) {
  if (!value) return 'Sin fecha';
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return String(value);
  return date.toLocaleString('es-CO', { dateStyle: 'medium', timeStyle: 'short' });
}

export function formatTime(date = new Date()) {
  return date.toLocaleTimeString('es-CO', { hour: '2-digit', minute: '2-digit', second: '2-digit' });
}

// Convierte "2026-12-05T14:00:00" al formato que acepta <input type="datetime-local">
export function toInputDateTime(value) {
  return value ? String(value).slice(0, 16) : '';
}

export function statusBadge(status) {
  return `<span class="badge badge--${escapeHtml(String(status).toLowerCase())}">${escapeHtml(STATUS_LABELS[status] ?? status)}</span>`;
}

export function skeletonCards(count = 3) {
  return Array.from({ length: count }, () => `
    <div class="card skeleton" aria-hidden="true">
      <div class="skeleton__line skeleton__line--sm"></div>
      <div class="skeleton__line skeleton__line--lg"></div>
      <div class="skeleton__line"></div>
      <div class="skeleton__line"></div>
      <div class="skeleton__bar"></div>
    </div>`).join('');
}

// ---- Alertas (toasts) --------------------------------------------------

export function toast(message, type = 'info') {
  const container = document.getElementById('toasts');
  if (!container) return alert(message);
  const el = document.createElement('div');
  el.className = `toast toast--${type}`;
  el.setAttribute('role', type === 'error' ? 'alert' : 'status');
  el.innerHTML = `<span>${escapeHtml(message)}</span><button class="toast__close" aria-label="Cerrar">&times;</button>`;
  el.querySelector('button').addEventListener('click', () => el.remove());
  container.appendChild(el);
  setTimeout(() => el.remove(), type === 'error' ? 7000 : 4500);
}

// ---- Errores por campo -------------------------------------------------

export function clearFieldErrors(form) {
  form.querySelectorAll('.field--error').forEach((field) => field.classList.remove('field--error'));
  form.querySelectorAll('[aria-invalid]').forEach((input) => input.removeAttribute('aria-invalid'));
  form.querySelectorAll('.field__error').forEach((msg) => msg.remove());
}

function setFieldError(form, name, message) {
  const input = form.elements.namedItem(name);
  const field = input?.closest?.('.field');
  if (!field) return false;
  field.classList.add('field--error');
  input.setAttribute('aria-invalid', 'true');
  const msg = document.createElement('small');
  msg.className = 'field__error';
  msg.textContent = message;
  field.appendChild(msg);
  return true;
}

// Marca en rojo los campos con error y devuelve cuántos pudo ubicar en el formulario.
export function applyFieldErrors(form, fieldErrors = {}) {
  clearFieldErrors(form);
  const applied = Object.entries(fieldErrors).filter(([name, msg]) => setFieldError(form, name, msg)).length;
  form.querySelector('.field--error input, .field--error select, .field--error textarea')?.focus();
  return applied;
}

// Quita el error de un campo en cuanto el usuario lo corrige.
export function watchFieldErrors(form) {
  form.addEventListener('input', (e) => {
    const field = e.target.closest('.field');
    if (!field?.classList.contains('field--error')) return;
    field.classList.remove('field--error');
    e.target.removeAttribute('aria-invalid');
    field.querySelector('.field__error')?.remove();
  });
}

// Muestra el error del backend de forma amigable según su código HTTP.
// Si se pasa un formulario, los errores de validación se marcan junto a cada campo.
export function showApiError(error, form) {
  if (error?.status === 401) return; // api.js ya cerró la sesión y redirigió
  const fieldErrors = error?.fieldErrors ?? {};
  const total = Object.keys(fieldErrors).length;
  const applied = form ? applyFieldErrors(form, fieldErrors) : 0;

  let message = error?.message ?? 'Error inesperado';
  if (total && applied < total) {
    message += ` (${Object.entries(fieldErrors).map(([f, m]) => `${f}: ${m}`).join('; ')})`;
  }

  if (error?.status === 403) return toast(`Acceso denegado: ${message}`, 'error');
  if ([400, 404, 409].includes(error?.status)) return toast(message, 'warning');
  toast(message, 'error');
}

// ---- Modales -----------------------------------------------------------

const modalTriggers = new WeakMap();

function modalControls(modal) {
  return [...modal.querySelectorAll('button, input, select, textarea, a[href], [tabindex]')]
    .filter((control) => !control.disabled && control.tabIndex >= 0 && control.getClientRects().length > 0);
}

function keepFocusInModal(event, modal) {
  if (event.key !== 'Tab') return;
  const controls = modalControls(modal);
  if (!controls.length) return;
  const first = controls[0];
  const last = controls.at(-1);
  const active = document.activeElement;
  if (!controls.includes(active) || active === (event.shiftKey ? first : last)) {
    event.preventDefault();
    (event.shiftKey ? last : first).focus();
  }
}

export function openModal(id) {
  const modal = document.getElementById(id);
  if (!modal.hidden) return;
  modalTriggers.set(modal, document.activeElement);
  modal.hidden = false;
  document.body.classList.add('no-scroll');
  modalControls(modal)[0]?.focus();
}

export function closeModal(id) {
  const modal = document.getElementById(id);
  modal.hidden = true;
  if (!document.querySelector('.modal:not([hidden])')) document.body.classList.remove('no-scroll');
  modalTriggers.get(modal)?.focus();
  modalTriggers.delete(modal);
}

export function isModalOpen(id) {
  const modal = document.getElementById(id);
  return Boolean(modal && !modal.hidden);
}

export function setupModals() {
  document.querySelectorAll('.modal[id]').forEach((modal) => {
    modal.addEventListener('click', (e) => {
      if (e.target === modal || e.target.closest('[data-close]')) closeModal(modal.id);
    });
  });
  document.addEventListener('keydown', (e) => {
    const open = [...document.querySelectorAll('.modal[id]:not([hidden])')].pop();
    if (!open) return;
    if (e.key === 'Escape') closeModal(open.id);
    else keepFocusInModal(e, open);
  });
}

// Diálogo de confirmación propio (reemplaza window.confirm). Devuelve Promise<boolean>.
export function confirmDialog({ title = 'Confirmar', message, confirmText = 'Confirmar', danger = false }) {
  return new Promise((resolve) => {
    const previousFocus = document.activeElement;
    const overlay = document.createElement('div');
    overlay.className = 'modal';
    overlay.innerHTML = `
      <div class="modal__dialog modal__dialog--sm" role="alertdialog" aria-modal="true" aria-labelledby="confirm-title" aria-describedby="confirm-msg">
        <h2 id="confirm-title"></h2>
        <p id="confirm-msg" class="confirm__msg"></p>
        <footer class="modal__footer">
          <button type="button" class="btn btn--ghost" data-answer="no">Volver</button>
          <button type="button" class="btn ${danger ? 'btn--danger' : 'btn--primary'}" data-answer="yes"></button>
        </footer>
      </div>`;
    overlay.querySelector('#confirm-title').textContent = title;
    overlay.querySelector('#confirm-msg').textContent = message;
    overlay.querySelector('[data-answer="yes"]').textContent = confirmText;

    const finish = (answer) => {
      document.removeEventListener('keydown', onKey, true);
      overlay.remove();
      if (!document.querySelector('.modal:not([hidden])')) document.body.classList.remove('no-scroll');
      previousFocus?.focus?.();
      resolve(answer);
    };
    const onKey = (e) => {
      if (e.key === 'Escape') {
        e.stopPropagation();
        finish(false);
      }
      if (e.key === 'Tab') {
        e.stopPropagation();
        keepFocusInModal(e, overlay);
      }
    };
    overlay.addEventListener('click', (e) => {
      if (e.target === overlay) return finish(false);
      const button = e.target.closest('[data-answer]');
      if (button) finish(button.dataset.answer === 'yes');
    });

    document.addEventListener('keydown', onKey, true);
    document.body.appendChild(overlay);
    document.body.classList.add('no-scroll');
    overlay.querySelector(danger ? '[data-answer="no"]' : '[data-answer="yes"]').focus();
  });
}

export function setLoading(button, loading, text = 'Procesando…') {
  if (!button) return;
  if (loading) {
    button.dataset.label = button.textContent;
    button.textContent = text;
    button.disabled = true;
    button.setAttribute('aria-busy', 'true');
  } else {
    button.textContent = button.dataset.label ?? button.textContent;
    button.disabled = false;
    button.removeAttribute('aria-busy');
  }
}
