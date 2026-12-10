// Punto de entrada de la vista principal: protege la página,
// pinta la barra superior y arma la navegación según el rol.
import { getUser, getToken, isAuthenticated, isAdmin, logout, watchTokenExpiry } from './auth.js';
import { setupModals } from './ui.js';
import { initWorkshops, loadWorkshops } from './workshops.js';
import { initEnrollments, loadMyEnrollments } from './enrollments.js';
import { initAdmin } from './admin.js';
import { initUsers } from './users.js';
import { initOccupancy, loadOccupancy } from './occupancy.js';

// Pestañas y módulos que se activan para cada rol.
const ROLES = {
  USER: {
    tabs: [
      { id: 'catalog', label: 'Catálogo', onShow: loadWorkshops },
      { id: 'my-enrollments', label: 'Mis inscripciones', badge: 'my-enrollments-count', onShow: loadMyEnrollments },
    ],
    init: [initEnrollments],
  },
  ADMIN: {
    tabs: [
      { id: 'catalog', label: 'Talleres', onShow: loadWorkshops },
      { id: 'occupancy', label: 'Ocupación', onShow: loadOccupancy },
      { id: 'users', label: 'Gestión de usuarios' },
    ],
    init: [initAdmin, initOccupancy, initUsers],
  },
};

const role = isAdmin() ? ROLES.ADMIN : ROLES.USER;

function showView(id) {
  const tab = role.tabs.find((t) => t.id === id) ?? role.tabs[0];
  document.querySelectorAll('.view').forEach((view) => { view.hidden = view.id !== `view-${tab.id}`; });
  document.querySelectorAll('.tabs__item').forEach((button) => {
    const active = button.dataset.view === tab.id;
    button.classList.toggle('is-active', active);
    if (active) button.setAttribute('aria-current', 'page');
    else button.removeAttribute('aria-current');
  });
  if (location.hash !== `#${tab.id}`) history.replaceState(null, '', `#${tab.id}`);
  document.title = `${tab.label} · CampusTech Hub`;
  tab.onShow?.();
}

function renderTopbar() {
  const user = getUser();
  document.getElementById('user-name').textContent = user.name;
  document.getElementById('user-avatar').textContent = (user.name ?? '?').trim().charAt(0).toUpperCase();
  const rolePill = document.getElementById('user-role');
  rolePill.textContent = user.role;
  rolePill.classList.add(`role-pill--${user.role.toLowerCase()}`);

  const nav = document.getElementById('tabs');
  nav.innerHTML = role.tabs.map((t) => `
    <button class="tabs__item" data-view="${t.id}">
      ${t.label}${t.badge ? ` <span class="tabs__badge" id="${t.badge}" hidden></span>` : ''}
    </button>`).join('');
  nav.addEventListener('click', (e) => {
    const button = e.target.closest('[data-view]');
    if (button) showView(button.dataset.view);
  });

  document.getElementById('logout-btn').addEventListener('click', () => logout('logout'));
}

if (!isAuthenticated()) {
  logout(getToken() ? 'expired' : undefined);
} else {
  watchTokenExpiry();
  if (isAdmin()) document.getElementById('catalog-title').textContent = 'Administración de talleres';
  renderTopbar();
  setupModals();
  initWorkshops();
  role.init.forEach((init) => init());
  showView(location.hash.slice(1));
  window.addEventListener('hashchange', () => showView(location.hash.slice(1)));
}
