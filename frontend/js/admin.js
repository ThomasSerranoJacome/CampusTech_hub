// Panel de administración de talleres (solo ADMIN):
// crear / editar (POST, PUT), cambiar estado (PATCH) y lista de inscritos con descarga CSV.
import { WorkshopsApi } from './api.js';
import { WORKSHOP_STATUSES, STATUS_LABELS } from './config.js';
import { toWorkshop, toWorkshopPayload, toEnrollmentList } from './mappers.js';
import { catalog } from './workshops.js';
import {
  escapeHtml, formatDateTime, toInputDateTime, toast, showApiError, openModal, closeModal,
  setLoading, confirmDialog, applyFieldErrors, clearFieldErrors, watchFieldErrors,
} from './ui.js';

const form = document.getElementById('workshop-form');
const duplicateForm = document.getElementById('duplicate-workshop-form');
const attendeesBody = document.getElementById('attendees-body');
const csvButton = document.getElementById('attendees-csv');

let currentAttendees = { workshop: null, list: [] };

// ---- Botones en las tarjetas del catálogo ------------------------------

function adminActions(w) {
  const options = WORKSHOP_STATUSES.map(
    (s) => `<option value="${s}" ${s === w.status ? 'selected' : ''}>${STATUS_LABELS[s]}</option>`,
  ).join('');
  return `
    <button class="btn btn--secondary btn--sm" data-action="attendees" data-id="${w.id}">Inscritos (${w.occupiedSlots})</button>
    <button class="btn btn--danger-ghost btn--sm" data-action="delete" data-id="${w.id}">Eliminar</button>
    <button class="btn btn--ghost btn--sm" data-action="edit" data-id="${w.id}">Editar</button>
    <button class="btn btn--ghost btn--sm" data-action="duplicate" data-id="${w.id}">Duplicar</button>
    <select class="status-select" data-action="status" data-id="${w.id}" aria-label="Cambiar estado de ${escapeHtml(w.title)}">${options}</select>`;
}

// ---- Crear / editar ----------------------------------------------------

function openWorkshopForm(workshop) {
  form.reset();
  clearFieldErrors(form);
  const editing = Boolean(workshop);
  document.getElementById('workshop-modal-title').textContent = editing ? 'Editar taller' : 'Nuevo taller';
  form.querySelector('.edit-only').hidden = !editing;
  form.status.innerHTML = WORKSHOP_STATUSES.map((s) => `<option value="${s}">${STATUS_LABELS[s]}</option>`).join('');
  form.id.value = editing ? workshop.id : '';
  form.dataset.occupied = editing ? workshop.occupiedSlots : 0;
  form.dataset.originalStatus = editing ? workshop.status : '';

  if (editing) {
    form.title.value = workshop.title;
    form.description.value = workshop.description;
    form.mentorName.value = workshop.mentorName;
    form.category.value = workshop.category;
    form.dateTime.value = toInputDateTime(workshop.dateTime);
    form.maxCapacity.value = workshop.maxCapacity;
    form.status.value = workshop.status;
  }
  catalog.closeDetail();
  openModal('workshop-modal');
}

function validateWorkshop(data) {
  const errors = {};
  const required = {
    title: 'El título es obligatorio.',
    description: 'La descripción es obligatoria.',
    mentorName: 'Indica el nombre del mentor.',
    category: 'Indica la categoría o tecnología.',
    dateTime: 'Indica la fecha y hora.',
    maxCapacity: 'Indica la capacidad máxima.',
  };
  Object.entries(required).forEach(([field, msg]) => { if (!String(data[field] ?? '').trim()) errors[field] = msg; });

  const capacity = Number(data.maxCapacity);
  const occupied = Number(form.dataset.occupied ?? 0);
  if (!errors.maxCapacity && (!Number.isInteger(capacity) || capacity < 1)) {
    errors.maxCapacity = 'Debe ser un número entero positivo.';
  } else if (!errors.maxCapacity && capacity < occupied) {
    errors.maxCapacity = `No puede ser menor que los ${occupied} cupos ya ocupados.`;
  }
  if (!errors.dateTime && !data.id && new Date(data.dateTime) <= new Date()) {
    errors.dateTime = 'La fecha del taller debe ser futura.';
  }
  return errors;
}

async function submitWorkshop(e) {
  e.preventDefault();
  const data = Object.fromEntries(new FormData(form));
  const errors = validateWorkshop(data);
  if (Object.keys(errors).length) return applyFieldErrors(form, errors);

  const editing = Boolean(data.id);
  const payload = toWorkshopPayload({ ...data, status: editing ? data.status : 'PROGRAMADO' });
  const button = form.querySelector('button[type="submit"]');
  setLoading(button, true, 'Guardando…');
  try {
    if (editing) {
      await WorkshopsApi.update(data.id, payload);
      // PUT no modifica el estado: el cambio de estado va por PATCH /status.
      if (data.status && data.status !== form.dataset.originalStatus) {
        await WorkshopsApi.changeStatus(data.id, data.status);
      }
    } else {
      await WorkshopsApi.create(payload);
    }
    toast(editing ? 'Taller actualizado.' : 'Taller publicado.', 'success');
    closeModal('workshop-modal');
    await catalog.refresh();
  } catch (error) {
    showApiError(error, form); // 400: marca los campos que rechazó el backend
  } finally {
    setLoading(button, false);
  }
}

async function editWorkshop(id) {
  try {
    openWorkshopForm(toWorkshop(await WorkshopsApi.get(id)));
  } catch (error) {
    showApiError(error);
  }
}

async function deleteWorkshop(id, button) {
  const workshop = catalog.find(id);
  const confirmed = await confirmDialog({
    title: 'Eliminar taller',
    message: `¿Deseas eliminar «${workshop?.title ?? 'este taller'}»?`,
    confirmText: 'Sí, eliminar',
    danger: true,
  });
  if (!confirmed) return;

  setLoading(button, true, 'Eliminando…');
  try {
    await WorkshopsApi.delete(id);
    catalog.closeDetail();
    toast('Taller eliminado.', 'success');
    await catalog.refresh();
  } catch (error) {
    showApiError(error);
  } finally {
    setLoading(button, false);
  }
}

// ---- Cambio de estado --------------------------------------------------

async function changeStatus(id, select) {
  const workshop = catalog.find(id);
  const previous = workshop?.status;
  const status = select.value;

  if (status === 'CANCELADO' || status === 'FINALIZADO') {
    const confirmed = await confirmDialog({
      title: `Marcar como ${STATUS_LABELS[status].toLowerCase()}`,
      message: `"${workshop?.title ?? 'El taller'}" dejará de admitir nuevas inscripciones. ¿Deseas continuar?`,
      confirmText: status === 'CANCELADO' ? 'Sí, cancelar taller' : 'Sí, finalizar taller',
      danger: status === 'CANCELADO',
    });
    if (!confirmed) {
      select.value = previous;
      return;
    }
  }

  select.disabled = true;
  try {
    await WorkshopsApi.changeStatus(id, status);
    toast(`Estado actualizado a ${STATUS_LABELS[status]}.`, 'success');
    select.blur();
    await catalog.refresh();
  } catch (error) {
    showApiError(error);
    select.value = previous;
    select.disabled = false;
  }
}

function openDuplicateForm(id) {
  const workshop = catalog.find(id);
  duplicateForm.reset();
  duplicateForm.dataset.workshopId = id;
  document.getElementById('duplicate-workshop-original').textContent = workshop?.title ?? '';
  catalog.closeDetail();
  openModal('duplicate-workshop-modal');
}

async function submitDuplicate(event) {
  event.preventDefault();
  const dateTime = duplicateForm.elements.dateTime.value;
  const button = duplicateForm.querySelector('button[type="submit"]');

  setLoading(button, true, 'Duplicando…');
  try {
    await WorkshopsApi.duplicate(duplicateForm.dataset.workshopId, dateTime);
    closeModal('duplicate-workshop-modal');
    toast('Se creó una copia programada del taller.', 'success');
    await catalog.refresh();
  } catch (error) {
    showApiError(error);
  } finally {
    setLoading(button, false);
  }
}

// ---- Inscritos por taller (control de asistencia) -----------------------

async function showAttendees(id) {
  const workshop = catalog.find(id);
  currentAttendees = { workshop, list: [] };
  document.getElementById('attendees-title').textContent = `Inscritos · ${workshop?.title ?? ''}`;
  attendeesBody.innerHTML = '<p class="empty">Cargando…</p>';
  csvButton.disabled = true;
  catalog.closeDetail();
  openModal('attendees-modal');

  try {
    const list = toEnrollmentList(await WorkshopsApi.enrollments(id));
    currentAttendees.list = list;
    csvButton.disabled = list.length === 0;
    attendeesBody.innerHTML = list.length
      ? `<table class="table">
          <thead><tr><th>#</th><th>Nombre</th><th>Correo</th><th>Fecha de inscripción</th></tr></thead>
          <tbody>${list.map((e, i) => `
            <tr><td>${i + 1}</td><td>${escapeHtml(e.userName)}</td><td>${escapeHtml(e.userEmail)}</td>
            <td>${escapeHtml(formatDateTime(e.enrolledAt))}</td></tr>`).join('')}
          </tbody></table>
         <p class="muted table-foot">${list.length} de ${workshop?.maxCapacity ?? '?'} cupos ocupados</p>`
      : '<p class="empty">Aún no hay inscritos en este taller.</p>';
  } catch (error) {
    attendeesBody.innerHTML = '<p class="empty">No fue posible cargar la lista.</p>';
    showApiError(error);
  }
}

function downloadAttendeesCsv() {
  const { workshop, list } = currentAttendees;
  const quote = (v) => `"${String(v ?? '').replaceAll('"', '""')}"`;
  const rows = [
    ['#', 'Nombre', 'Correo', 'Fecha de inscripción', 'Asistió'],
    ...list.map((e, i) => [i + 1, e.userName, e.userEmail, formatDateTime(e.enrolledAt), '']),
  ];
  const csv = '﻿' + rows.map((r) => r.map(quote).join(';')).join('\r\n'); // BOM + ";" para Excel en español
  const url = URL.createObjectURL(new Blob([csv], { type: 'text/csv;charset=utf-8' }));
  const link = Object.assign(document.createElement('a'), {
    href: url,
    download: `inscritos-${(workshop?.title ?? 'taller').toLowerCase().replace(/[^a-z0-9áéíóúñ]+/gi, '-')}.csv`,
  });
  link.click();
  URL.revokeObjectURL(url);
}

// ---- Inicialización ----------------------------------------------------

export function initAdmin() {
  catalog.addActions(adminActions);
  catalog.on('attendees', showAttendees);
  catalog.on('edit', editWorkshop);
  catalog.on('delete', deleteWorkshop);
  catalog.on('status', changeStatus);
  catalog.on('duplicate', openDuplicateForm);
  duplicateForm.addEventListener('submit', submitDuplicate);

  const newButton = document.getElementById('new-workshop-btn');
  newButton.hidden = false;
  newButton.addEventListener('click', () => openWorkshopForm(null));
  form.addEventListener('submit', submitWorkshop);
  watchFieldErrors(form);
  csvButton.addEventListener('click', downloadAttendeesCsv);
}
