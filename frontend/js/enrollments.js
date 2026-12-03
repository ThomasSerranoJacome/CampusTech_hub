// Inscripciones (solo USER):
//  - botón "Inscribirme" / "Cancelar asistencia" en el catálogo
//  - vista "Mis inscripciones" (GET /api/enrollments/my)
import { WorkshopsApi, EnrollmentsApi } from './api.js';
import { toEnrollmentList } from './mappers.js';
import { catalog } from './workshops.js';
import {
  escapeHtml, formatDateTime, statusBadge, toast, showApiError, setLoading, confirmDialog,
} from './ui.js';

const container = document.getElementById('my-enrollments');

let myWorkshopIds = new Set();

async function refreshMyWorkshopIds() {
  const list = toEnrollmentList(await EnrollmentsApi.my());
  myWorkshopIds = new Set(list.map((e) => String(e.workshopId)));
  updateCounter(list);
}

// Contador de inscripciones activas en la pestaña (la crea app.js).
function updateCounter(list) {
  const counter = document.getElementById('my-enrollments-count');
  if (!counter) return;
  const active = list.filter((e) => !e.workshopStatus || ['PROGRAMADO', 'EN_CURSO'].includes(e.workshopStatus)).length;
  counter.textContent = active;
  counter.hidden = active === 0;
}

// ---- Botones en las tarjetas del catálogo ------------------------------

function enrollmentActions(w) {
  if (myWorkshopIds.has(String(w.id))) {
    return `
      <span class="tag tag--success">✓ Inscrito</span>
      ${w.status === 'PROGRAMADO'
        ? `<button class="btn btn--danger-ghost btn--sm" data-action="unenroll" data-id="${w.id}">Cancelar asistencia</button>`
        : ''}`;
  }
  let reason = '';
  if (w.status !== 'PROGRAMADO') reason = 'No admite inscripciones';
  else if (w.availableSlots <= 0) reason = 'Cupo lleno';
  return `<button class="btn btn--primary btn--sm" data-action="enroll" data-id="${w.id}" ${reason ? 'disabled' : ''}>
            ${reason ? escapeHtml(reason) : 'Inscribirme'}</button>`;
}

async function enroll(id, button) {
  setLoading(button, true, 'Inscribiendo…');
  try {
    await WorkshopsApi.enroll(id);
    toast('¡Inscripción confirmada! Tu cupo quedó reservado.', 'success');
  } catch (error) {
    showApiError(error); // 409: cupo lleno, ya inscrito o taller no disponible
  } finally {
    await catalog.refresh(); // muestra los cupos reales del servidor
  }
}

async function cancelEnrollment(id, button, title) {
  const confirmed = await confirmDialog({
    title: 'Cancelar asistencia',
    message: `¿Seguro que deseas cancelar tu inscripción a "${title ?? 'este taller'}"? El cupo quedará libre para otra persona.`,
    confirmText: 'Sí, cancelar',
    danger: true,
  });
  if (!confirmed) return false;

  setLoading(button, true, 'Cancelando…');
  try {
    await WorkshopsApi.cancelEnrollment(id);
    toast('Inscripción cancelada. El cupo fue liberado.', 'success');
    return true;
  } catch (error) {
    showApiError(error);
    setLoading(button, false);
    return false;
  }
}

// ---- Vista "Mis inscripciones" -----------------------------------------

export async function loadMyEnrollments() {
  container.innerHTML = '<p class="empty">Cargando inscripciones…</p>';
  try {
    const list = toEnrollmentList(await EnrollmentsApi.my())
      .sort((a, b) => new Date(b.workshopDateTime) - new Date(a.workshopDateTime));
    updateCounter(list);
    if (!list.length) {
      container.innerHTML = `
        <div class="empty">
          <p>Aún no te has inscrito a ningún taller.</p>
          <a class="btn btn--secondary btn--sm" href="#catalog">Ver catálogo</a>
        </div>`;
      return;
    }
    container.innerHTML = `
      <table class="table">
        <thead><tr><th>Taller</th><th>Fecha del taller</th><th>Estado</th><th>Inscrito el</th><th><span class="sr-only">Acciones</span></th></tr></thead>
        <tbody>${list.map((e) => `
          <tr>
            <td data-label="Taller"><strong>${escapeHtml(e.workshopTitle)}</strong>${e.mentorName ? `<br><span class="muted">${escapeHtml(e.mentorName)}</span>` : ''}</td>
            <td data-label="Fecha">${escapeHtml(formatDateTime(e.workshopDateTime))}</td>
            <td data-label="Estado">${e.workshopStatus ? statusBadge(e.workshopStatus) : '—'}</td>
            <td data-label="Inscrito el">${escapeHtml(formatDateTime(e.enrolledAt))}</td>
            <td class="right">${!e.workshopStatus || e.workshopStatus === 'PROGRAMADO'
              ? `<button class="btn btn--danger-ghost btn--sm" data-id="${e.workshopId}" data-title="${escapeHtml(e.workshopTitle)}">Cancelar</button>`
              : '<span class="muted">No cancelable</span>'}</td>
          </tr>`).join('')}
        </tbody>
      </table>`;
  } catch (error) {
    container.innerHTML = '<p class="empty">No fue posible cargar tus inscripciones.</p>';
    showApiError(error);
  }
}

// ---- Inicialización ----------------------------------------------------

export function initEnrollments() {
  catalog.beforeLoad(refreshMyWorkshopIds);
  catalog.addActions(enrollmentActions);
  catalog.on('enroll', enroll);
  catalog.on('unenroll', async (id, button) => {
    if (await cancelEnrollment(id, button, catalog.find(id)?.title)) await catalog.refresh();
  });

  container.addEventListener('click', async (e) => {
    const button = e.target.closest('button[data-id]');
    if (button && await cancelEnrollment(button.dataset.id, button, button.dataset.title)) loadMyEnrollments();
  });
}
