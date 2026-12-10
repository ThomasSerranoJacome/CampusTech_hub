import { WorkshopsApi } from './api.js';
import { escapeHtml, showApiError, statusBadge } from './ui.js';

const table = document.getElementById('occupancy-body');
const refresh = document.getElementById('refresh-occupancy');

export async function loadOccupancy() {
  if (refresh.disabled) return;

  refresh.disabled = true;
  table.innerHTML = '<p class="empty">Cargando ocupación…</p>';
  try {
    const workshops = await WorkshopsApi.occupancy();
    table.innerHTML = workshops.length
      ? `<table class="table">
          <thead><tr><th>Taller</th><th>Estado</th><th>Cupos ocupados</th><th>Disponibles</th><th>Ocupación</th></tr></thead>
          <tbody>${workshops.map((workshop) => `<tr>
            <th scope="row">${escapeHtml(workshop.title)}</th>
            <td>${statusBadge(workshop.status)}</td>
            <td>${workshop.occupiedSlots} de ${workshop.maxCapacity}</td>
            <td>${workshop.availableSlots}</td>
            <td>${workshop.occupancyPercentage}%</td>
          </tr>`).join('')}</tbody>
        </table>`
      : '<p class="empty">Todavía no hay talleres publicados.</p>';
  } catch (error) {
    table.innerHTML = '<p class="empty">No fue posible cargar la ocupación.</p>';
    showApiError(error);
  } finally {
    refresh.disabled = false;
  }
}

export function initOccupancy() {
  refresh.addEventListener('click', loadOccupancy);
}
