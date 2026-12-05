// Catálogo de talleres (ADMIN y USER): listado, filtros, detalle y refresco automático de cupos.
// Los módulos de cada rol (enrollments.js, admin.js) agregan sus botones y acciones
// a las tarjetas mediante el objeto `catalog`, sin modificar este archivo.
import { WorkshopsApi } from './api.js';
import { WORKSHOP_STATUSES, STATUS_LABELS, CATEGORIES, REFRESH_INTERVAL_MS } from './config.js';
import { toWorkshopList, toWorkshop } from './mappers.js';
import {
  escapeHtml, formatDateTime, formatTime, statusBadge, showApiError, skeletonCards,
  openModal, closeModal, isModalOpen,
} from './ui.js';

const grid = document.getElementById('workshops-grid');
const filtersForm = document.getElementById('filters');
const summary = document.getElementById('catalog-summary');
const updatedLabel = document.getElementById('last-updated');
const detailBody = document.getElementById('detail-body');
const detailActions = document.getElementById('detail-actions');

const STATUS_ORDER = Object.fromEntries(WORKSHOP_STATUSES.map((s, i) => [s, i]));

let workshops = [];
let loading = false;
let detailId = null;

const actionRenderers = []; // (workshop) => html con botones
const actionHandlers = {}; // nombre -> (id, elemento) => void
const beforeLoadHooks = []; // () => Promise, se ejecutan junto al listado

// API de extensión para los módulos por rol.
export const catalog = {
  addActions(renderFn) { actionRenderers.push(renderFn); },
  on(action, handler) { actionHandlers[action] = handler; },
  beforeLoad(hook) { beforeLoadHooks.push(hook); },
  find(id) { return workshops.find((w) => String(w.id) === String(id)); },
  // Recarga el catálogo y, si el detalle está abierto, también lo actualiza.
  async refresh() {
    await loadWorkshops({ silent: true });
    if (detailId !== null && isModalOpen('detail-modal')) await showDetail(detailId, { keepOpen: true });
  },
  closeDetail() { if (isModalOpen('detail-modal')) closeModal('detail-modal'); },
};

// ---- Carga y render ----------------------------------------------------

function currentFilters() {
  return {
    status: filtersForm.status.value,
    category: filtersForm.category.value.trim(),
  };
}

// Programados primero, luego por fecha más próxima.
function byStatusAndDate(a, b) {
  return (STATUS_ORDER[a.status] ?? 9) - (STATUS_ORDER[b.status] ?? 9)
    || new Date(a.dateTime) - new Date(b.dateTime);
}

export async function loadWorkshops({ silent = false } = {}) {
  if (loading) return;
  loading = true;
  if (!silent) grid.innerHTML = skeletonCards(3);
  try {
    const [list] = await Promise.all([
      WorkshopsApi.list(currentFilters()),
      ...beforeLoadHooks.map((hook) => hook()),
    ]);
    workshops = toWorkshopList(list).sort(byStatusAndDate);
    render();
    updatedLabel.textContent = `Actualizado a las ${formatTime()}`;
  } catch (error) {
    if (!silent) {
      grid.innerHTML = '<p class="empty">No fue posible cargar los talleres.</p>';
      summary.textContent = '';
    }
    showApiError(error);
  } finally {
    loading = false;
  }
}

function render() {
  const scheduled = workshops.filter((w) => w.status === 'PROGRAMADO');
  const freeSlots = scheduled.reduce((acc, w) => acc + w.availableSlots, 0);
  summary.innerHTML = workshops.length ? `
    <span><strong>${workshops.length}</strong> ${workshops.length === 1 ? 'taller' : 'talleres'}</span>
    <span><strong>${scheduled.length}</strong> ${scheduled.length === 1 ? 'programado' : 'programados'}</span>
    <span><strong>${freeSlots}</strong> ${freeSlots === 1 ? 'cupo libre' : 'cupos libres'}</span>` : '';

  if (!workshops.length) {
    const filtered = currentFilters().status || currentFilters().category;
    grid.innerHTML = `<p class="empty">${filtered ? 'No hay talleres que coincidan con los filtros.' : 'Todavía no hay talleres publicados.'}</p>`;
    return;
  }
  grid.innerHTML = workshops.map(cardTemplate).join('');
}

function capacityBar(w) {
  const pct = w.maxCapacity ? Math.round((w.occupiedSlots / w.maxCapacity) * 100) : 0;
  const level = pct >= 100 ? 'full' : pct >= 75 ? 'high' : 'ok';
  return `
    <div class="capacity">
      <div class="capacity__text">
        <span><strong>${w.availableSlots}</strong> ${w.availableSlots === 1 ? 'cupo disponible' : 'cupos disponibles'}</span>
        <span class="muted">${w.occupiedSlots}/${w.maxCapacity} ocupados</span>
      </div>
      <div class="capacity__bar" role="progressbar" aria-valuemin="0" aria-valuemax="${w.maxCapacity}" aria-valuenow="${w.occupiedSlots}" aria-label="Cupos ocupados">
        <div class="capacity__fill capacity__fill--${level}" style="--fill:${Math.max(0, Math.min(pct, 100)) / 100}"></div>
      </div>
    </div>`;
}

const renderActions = (w) => actionRenderers.map((fn) => fn(w)).join('');

function cardTemplate(w) {
  return `
    <article class="workshop card">
      <header class="workshop__header">
        <span class="tag">${escapeHtml(w.category)}</span>
        ${statusBadge(w.status)}
      </header>
      <h2 class="workshop__title">${escapeHtml(w.title)}</h2>
      <p class="workshop__desc">${escapeHtml(w.description)}</p>
      <dl class="workshop__meta">
        <div><dt>Mentor</dt><dd>${escapeHtml(w.mentorName)}</dd></div>
        <div><dt>Fecha</dt><dd>${escapeHtml(formatDateTime(w.dateTime))}</dd></div>
      </dl>
      ${capacityBar(w)}
      <footer class="workshop__actions">
        <button class="btn btn--link btn--sm" data-action="detail" data-id="${w.id}">Ver detalle</button>
        ${renderActions(w)}
      </footer>
    </article>`;
}

// ---- Detalle (GET /api/workshops/{id}) --------------------------------

async function showDetail(id, { keepOpen = false } = {}) {
  detailId = id;
  if (!keepOpen) {
    detailBody.innerHTML = '<p class="empty">Cargando detalle…</p>';
    detailActions.innerHTML = '';
    openModal('detail-modal');
  }
  try {
    const w = toWorkshop(await WorkshopsApi.get(id));
    document.getElementById('detail-title').textContent = w.title;
    detailBody.innerHTML = `
      <div class="detail__tags"><span class="tag">${escapeHtml(w.category)}</span>${statusBadge(w.status)}</div>
      <p class="detail__desc">${escapeHtml(w.description)}</p>
      <dl class="detail__grid">
        <div><dt>Mentor</dt><dd>${escapeHtml(w.mentorName)}</dd></div>
        <div><dt>Fecha y hora</dt><dd>${escapeHtml(formatDateTime(w.dateTime))}</dd></div>
        <div><dt>Capacidad máxima</dt><dd>${w.maxCapacity}</dd></div>
        <div><dt>Estado</dt><dd>${escapeHtml(STATUS_LABELS[w.status] ?? w.status)}</dd></div>
      </dl>
      ${capacityBar(w)}`;
    detailActions.innerHTML = renderActions(w);
  } catch (error) {
    if (!keepOpen) detailBody.innerHTML = '<p class="empty">No fue posible cargar el taller.</p>';
    showApiError(error);
  }
}

// ---- Delegación de eventos ---------------------------------------------

function bindActions(root) {
  root.addEventListener('click', (e) => {
    const button = e.target.closest('button[data-action]');
    if (button && root.contains(button)) actionHandlers[button.dataset.action]?.(button.dataset.id, button);
  });
  root.addEventListener('change', (e) => {
    const select = e.target.closest('select[data-action]');
    if (select && root.contains(select)) actionHandlers[select.dataset.action]?.(select.dataset.id, select);
  });
}

// Refresca los cupos en segundo plano sin interrumpir al usuario.
function startAutoRefresh() {
  const canRefresh = () => !document.hidden
    && !document.getElementById('view-catalog').hidden
    && !document.querySelector('.modal:not([hidden])')
    && !grid.contains(document.activeElement);

  setInterval(() => { if (canRefresh()) loadWorkshops({ silent: true }); }, REFRESH_INTERVAL_MS);
  document.addEventListener('visibilitychange', () => { if (canRefresh()) loadWorkshops({ silent: true }); });
}

// ---- Inicialización ----------------------------------------------------

export function initWorkshops() {
  document.getElementById('filter-status').insertAdjacentHTML('beforeend',
    WORKSHOP_STATUSES.map((s) => `<option value="${s}">${STATUS_LABELS[s]}</option>`).join(''));
  document.getElementById('category-options').innerHTML =
    CATEGORIES.map((c) => `<option value="${escapeHtml(c)}"></option>`).join('');

  filtersForm.addEventListener('submit', (e) => { e.preventDefault(); loadWorkshops(); });
  filtersForm.addEventListener('reset', () => setTimeout(loadWorkshops));
  filtersForm.status.addEventListener('change', () => loadWorkshops());
  document.getElementById('refresh-btn').addEventListener('click', () => loadWorkshops());

  catalog.on('detail', (id) => showDetail(id));
  bindActions(grid);
  bindActions(detailActions);
  startAutoRefresh();
}
