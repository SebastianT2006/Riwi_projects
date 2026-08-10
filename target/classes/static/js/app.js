/**
 * Estado global de la aplicación en el frontend.
 *
 * Se guarda en memoria y en localStorage la sesión del usuario,
 * así como las listas de vacantes, postulaciones, entrevistas y entrevistadores.
 */
let state = {
    token: localStorage.getItem('token') || null,
    userRole: localStorage.getItem('userRole') || null,
    fullName: localStorage.getItem('fullName') || null,
    activeTab: 'vacancies',
    vacancies: [],
    myApplications: [],
    recruiterApplications: [],
    interviews: [],
    interviewers: []
};

/**
 * Helper para realizar llamadas a la API.
 *
 * Agrega automáticamente el token JWT cuando existe,
 * interpreta la respuesta JSON, maneja errores y cierra sesión
 * si la API devuelve 401/403.
 */
async function apiFetch(url, options = {}) {
    const headers = {
        'Content-Type': 'application/json',
        ...(state.token && { 'Authorization': `Bearer ${state.token}` }),
        ...options.headers
    };

    const config = {
        ...options,
        headers
    };

    try {
        const response = await fetch(url, config);
        
        // Handle 401 Unauthorized / Expired Token
        if (response.status === 401 || response.status === 403) {
            showToast('Sesión vencida o no autorizada. Por favor ingresa de nuevo.', 'danger');
            logout();
            return null;
        }

        // Check if there is no content to parse (e.g. 201 Created with no body, or 204 No Content)
        const contentType = response.headers.get('content-type');
        if (response.ok) {
            if (contentType && contentType.includes('application/json')) {
                return await response.json();
            }
            return true; // request succeeded but no JSON body returned
        } else {
            // Try to extract error message
            let errorMessage = 'Ha ocurrido un error inesperado';
            if (contentType && contentType.includes('application/json')) {
                const errData = await response.json();
                errorMessage = errData.error || errData.message || errorMessage;
            } else {
                const text = await response.text();
                errorMessage = text || errorMessage;
            }
            throw new Error(errorMessage);
        }
    } catch (error) {
        console.error(`API Error on ${url}:`, error);
        showToast(error.message, 'danger');
        throw error;
    }
}

/**
 * Muestra una notificación breve en pantalla.
 *
 * Se usa para avisos de éxito, error o información leve.
 */
function showToast(message, type = 'info') {
    const toast = document.getElementById('toast');
    toast.className = `toast ${type}`;
    toast.innerHTML = `
        <i data-lucide="${type === 'success' ? 'check-circle' : type === 'danger' ? 'alert-triangle' : 'info'}"></i>
        <span>${message}</span>
    `;
    lucide.createIcons();
    toast.classList.remove('hidden');

    setTimeout(() => {
        toast.classList.add('hidden');
    }, 4500);
}

/**
 * Inicializa la aplicación al cargar la página.
 *
 * Decide si muestra el formulario de autenticación o el dashboard,
 * según si el usuario ya tiene un token válido en localStorage.
 */
document.addEventListener('DOMContentLoaded', () => {
    initApp();
    setupEventListeners();
});

function initApp() {
    if (state.token) {
        // Authenticated flow
        document.getElementById('auth-section').classList.add('hidden');
        document.getElementById('app-header').classList.remove('hidden');
        document.getElementById('dashboard-section').classList.remove('hidden');
        
        // Set Header details
        document.getElementById('header-user-name').textContent = state.fullName;
        document.getElementById('header-user-role').textContent = translateRole(state.userRole);

        renderTabsNav();
        switchTab(state.activeTab);
    } else {
        // Unauthenticated flow
        document.getElementById('auth-section').classList.remove('hidden');
        document.getElementById('app-header').classList.add('hidden');
        document.getElementById('dashboard-section').classList.add('hidden');
    }
    lucide.createIcons();
}

/**
 * Traduce el rol técnico del backend a una etiqueta amigable en español.
 */
function translateRole(role) {
    if (role === 'ADMIN') return 'Administrador';
    if (role === 'RECRUITER') return 'Reclutador';
    return 'Candidato';
}

/**
 * Cierra la sesión del usuario y resetea el estado local.
 */
function logout() {
    localStorage.clear();
    state.token = null;
    state.userRole = null;
    state.fullName = null;
    initApp();
    showToast('Sesión cerrada con éxito', 'success');
}

/**
 * Renderiza la navegación de pestañas del dashboard según rol.
 */
function renderTabsNav() {
    const nav = document.getElementById('role-tabs-nav');
    let tabsHTML = `
        <button class="tab-link active" data-tab="vacancies">
            <i data-lucide="briefcase"></i>
            <span>Vacantes</span>
        </button>
    `;

    if (state.userRole === 'CANDIDATE') {
        tabsHTML += `
            <button class="tab-link" data-tab="my-applications">
                <i data-lucide="file-text"></i>
                <span>Mis Postulaciones</span>
            </button>
        `;
    } else if (state.userRole === 'RECRUITER' || state.userRole === 'ADMIN') {
        tabsHTML += `
            <button class="tab-link" data-tab="recruiter-applications">
                <i data-lucide="users"></i>
                <span>Postulaciones</span>
            </button>
            <button class="tab-link" data-tab="interviews">
                <i data-lucide="calendar"></i>
                <span>Entrevistas</span>
            </button>
        `;
    }

    nav.innerHTML = tabsHTML;
    lucide.createIcons();

    // Re-bind click events
    document.querySelectorAll('.tab-link').forEach(btn => {
        btn.addEventListener('click', (e) => {
            const tabId = e.currentTarget.getAttribute('data-tab');
            switchTab(tabId);
        });
    });
}

// Handle switching between tabs
/**
 * Cambia la pestaña activa y actualiza el contenido mostrado.
 *
 * También invoca la carga de datos correspondiente a cada vista.
 */
function switchTab(tabId) {
    state.activeTab = tabId;
    
    // Update Nav buttons
    document.querySelectorAll('.tab-link').forEach(btn => {
        if (btn.getAttribute('data-tab') === tabId) {
            btn.classList.add('active');
        } else {
            btn.classList.remove('active');
        }
    });

    // Show appropriate Content Pane
    document.querySelectorAll('.tab-pane').forEach(pane => {
        pane.classList.remove('active');
    });

    // Display correct panel
    const targetPaneId = `view-${tabId}`;
    const targetPane = document.getElementById(targetPaneId);
    if (targetPane) {
        targetPane.classList.add('active');
    }

    // Trigger tab-specific loading logic
    if (tabId === 'vacancies') {
        loadVacancies();
    } else if (tabId === 'my-applications') {
        loadMyApplications();
    } else if (tabId === 'recruiter-applications') {
        loadRecruiterApplications();
    } else if (tabId === 'interviews') {
        loadInterviews();
    }
}

/**
 * Carga la lista de vacantes desde la API y actualiza el estado.
 *
 * También muestra u oculta el botón de creación de vacante
 * según el rol del usuario.
 */
async function loadVacancies() {
    const grid = document.getElementById('vacancies-grid');
    grid.innerHTML = '<div class="loading-spinner"></div>';

    // Show "New Vacancy" button for Recruiters / Admins
    const btnCreate = document.getElementById('btn-create-vacancy-modal');
    if (state.userRole === 'RECRUITER' || state.userRole === 'ADMIN') {
        btnCreate.classList.remove('hidden');
    } else {
        btnCreate.classList.add('hidden');
    }

    try {
        const vacancies = await apiFetch('/api/vacancies');
        if (vacancies) {
            state.vacancies = vacancies;
            renderVacanciesList();
        }
    } catch (e) {
        grid.innerHTML = `<p class="error-msg">Error al cargar vacantes: ${e.message}</p>`;
    }
}

function renderVacanciesList() {
    const grid = document.getElementById('vacancies-grid');
    const searchVal = document.getElementById('filter-search').value.toLowerCase().trim();
    const workmodeVal = document.getElementById('filter-workmode').value;

    let filtered = state.vacancies;

    // Apply client-side filters
    if (searchVal) {
        filtered = filtered.filter(v => 
            v.title.toLowerCase().includes(searchVal) || 
            v.area.toLowerCase().includes(searchVal) ||
            v.description.toLowerCase().includes(searchVal)
        );
    }
    if (workmodeVal) {
        filtered = filtered.filter(v => v.workMode === workmodeVal);
    }

    if (filtered.length === 0) {
        grid.innerHTML = `
            <div class="card" style="grid-column: 1/-1; padding: 40px; text-align: center;">
                <i data-lucide="search-code" style="width: 48px; height: 48px; color: var(--text-muted); margin-bottom: 12px;"></i>
                <h3>No se encontraron vacantes</h3>
                <p style="color: var(--text-muted); margin-top: 4px;">Intenta ajustar los filtros de búsqueda.</p>
            </div>
        `;
        lucide.createIcons();
        return;
    }

    grid.innerHTML = filtered.map(v => {
        const isOwnerOrAdmin = state.userRole === 'ADMIN' || (state.userRole === 'RECRUITER' && v.recruiterName === state.fullName);
        const isCandidate = state.userRole === 'CANDIDATE';
        const isClosed = v.status === 'CLOSED';
        
        let actionButtons = '';
        if (isCandidate) {
            actionButtons = `<button class="btn btn-primary btn-sm apply-btn" data-id="${v.id}" ${isClosed ? 'disabled' : ''}>
                                <i data-lucide="send"></i>
                                <span>Postularme</span>
                             </button>`;
        } else if (isOwnerOrAdmin) {
            actionButtons = `
                <button class="btn btn-secondary btn-icon-only edit-vacancy-btn" data-id="${v.id}" title="Editar vacante">
                    <i data-lucide="edit-3"></i>
                </button>
                <button class="btn btn-danger btn-icon-only toggle-vacancy-status-btn" data-id="${v.id}" data-status="${v.status}" title="${isClosed ? 'Abrir vacante' : 'Cerrar vacante'}">
                    <i data-lucide="${isClosed ? 'play' : 'square'}"></i>
                </button>
            `;
        }

        return `
            <div class="card vacancy-card">
                <div>
                    <div class="vac-card-header">
                        <h3 class="vac-card-title">${v.title}</h3>
                        <span class="badge status-${v.status}">${v.status === 'OPEN' ? 'Abierta' : 'Cerrada'}</span>
                    </div>
                    <div class="vac-card-meta">
                        <span class="meta-badge"><i data-lucide="map-pin"></i> ${translateWorkmode(v.workMode)}</span>
                        <span class="meta-badge"><i data-lucide="tag"></i> ${v.area}</span>
                        <span class="meta-badge"><i data-lucide="user"></i> ${v.recruiterName}</span>
                    </div>
                    <p class="vac-card-description">${v.description}</p>
                </div>
                <div class="vac-card-footer">
                    <span class="vac-card-salary">${formatSalary(v.salaryMin, v.salaryMax)}</span>
                    <div class="vac-card-actions">
                        ${actionButtons}
                    </div>
                </div>
            </div>
        `;
    }).join('');
    
    lucide.createIcons();

    // Bind event handlers
    document.querySelectorAll('.apply-btn').forEach(btn => {
        btn.addEventListener('click', (e) => {
            const id = e.currentTarget.getAttribute('data-id');
            applyToVacancy(id);
        });
    });

    document.querySelectorAll('.edit-vacancy-btn').forEach(btn => {
        btn.addEventListener('click', (e) => {
            const id = e.currentTarget.getAttribute('data-id');
            openEditVacancyModal(id);
        });
    });

    document.querySelectorAll('.toggle-vacancy-status-btn').forEach(btn => {
        btn.addEventListener('click', (e) => {
            const id = e.currentTarget.getAttribute('data-id');
            const currentStatus = e.currentTarget.getAttribute('data-status');
            toggleVacancyStatus(id, currentStatus);
        });
    });
}

/**
 * Traduce el modo de trabajo a texto en español.
 */
function translateWorkmode(mode) {
    if (mode === 'REMOTE') return 'Remoto';
    if (mode === 'HYBRID') return 'Híbrido';
    return 'Presencial';
}

/**
 * Formatea los valores de salario para mostrarlos en el UI.
 */
function formatSalary(min, max) {
    if (!min && !max) return 'Salario No Especificado';
    if (min && !max) return `$${min.toLocaleString()} / mes`;
    if (!min && max) return `Hasta $${max.toLocaleString()} / mes`;
    return `$${min.toLocaleString()} - $${max.toLocaleString()} / mes`;
}

/**
 * Envía la postulación de un candidato a una vacante.
 */
async function applyToVacancy(vacancyId) {
    try {
        const res = await apiFetch('/api/applications', {
            method: 'POST',
            body: JSON.stringify({ vacancyId: parseInt(vacancyId) })
        });
        if (res) {
            showToast('¡Postulación enviada exitosamente!', 'success');
            loadVacancies();
        }
    } catch (e) {
        // Error toast is already triggered inside apiFetch
    }
}

// Toggle status of vacancy (Open / Closed)
async function toggleVacancyStatus(id, currentStatus) {
    const newStatus = currentStatus === 'OPEN' ? 'CLOSED' : 'OPEN';
    try {
        const res = await apiFetch(`/api/vacancies/${id}/status?status=${newStatus}`, {
            method: 'PATCH'
        });
        if (res) {
            showToast(`Vacante ${newStatus === 'OPEN' ? 'abierta' : 'cerrada'} con éxito`, 'success');
            loadVacancies();
        }
    } catch (e) {}
}

// ==========================================
// 2. MY APPLICATIONS TAB (Candidates Only)
// ==========================================

/**
 * Carga las postulaciones del candidato actual.
 */
async function loadMyApplications() {
    const list = document.getElementById('my-applications-list');
    list.innerHTML = '<div class="loading-spinner"></div>';

    try {
        const apps = await apiFetch('/api/applications/my');
        if (apps) {
            state.myApplications = apps;
            renderMyApplications();
        }
    } catch (e) {
        list.innerHTML = `<p class="error-msg">Error al cargar tus postulaciones: ${e.message}</p>`;
    }
}

/**
 * Renderiza la lista de postulaciones del candidato en el UI.
 */
function renderMyApplications() {
    const list = document.getElementById('my-applications-list');
    if (state.myApplications.length === 0) {
        list.innerHTML = `
            <div class="card" style="padding: 40px; text-align: center;">
                <i data-lucide="inbox" style="width: 48px; height: 48px; color: var(--text-muted); margin-bottom: 12px;"></i>
                <h3>No has postulado a ninguna vacante</h3>
                <p style="color: var(--text-muted); margin-top: 4px;">Explora la pestaña de vacantes y empieza tu camino.</p>
            </div>
        `;
        lucide.createIcons();
        return;
    }

    list.innerHTML = state.myApplications.map(app => {
        const obsSection = app.observations 
            ? `<div class="app-card-observations">
                 <strong>Observaciones del equipo de reclutamiento:</strong><br>
                 ${app.observations}
               </div>` 
            : '';

        return `
            <div class="card application-card">
                <div class="app-card-main">
                    <h3 class="app-card-title">${app.vacancyTitle}</h3>
                    <div class="app-card-timeline">
                        <span><i data-lucide="calendar"></i> Postulado el: ${formatDate(app.appliedAt)}</span>
                    </div>
                    ${obsSection}
                </div>
                <div>
                    <span class="badge status-${app.status}">${translateAppStatus(app.status)}</span>
                </div>
            </div>
        `;
    }).join('');
    lucide.createIcons();
}

/**
 * Traduce el estado de la aplicación a un texto amigable.
 */
function translateAppStatus(status) {
    const translations = {
        'PENDING': 'Pendiente',
        'REVIEWING': 'En Revisión',
        'INTERVIEW_SCHEDULED': 'Entrevista Programada',
        'INTERVIEWED': 'Entrevistado',
        'OFFERED': 'Oferta Enviada',
        'HIRED': 'Contratado 🎉',
        'REJECTED': 'Rechazado',
        'WITHDRAWN': 'Retirado'
    };
    return translations[status] || status;
}

/**
 * Formatea fechas recibidas desde la API.
 */
function formatDate(dateArr) {
    if (!dateArr) return 'N/A';
    if (typeof dateArr === 'string') return dateArr;
    if (Array.isArray(dateArr)) {
        // Spring Boot LocalDateTime might return array: [year, month, day]
        const y = dateArr[0];
        const m = String(dateArr[1]).padStart(2, '0');
        const d = String(dateArr[2]).padStart(2, '0');
        return `${d}/${m}/${y}`;
    }
    return dateArr;
}

// ==========================================
// 3. RECRUITER APPLICATIONS TAB
// ==========================================

/**
 * Carga las aplicaciones para el reclutador o admin.
 *
 * Busca las vacantes del reclutador y luego recibe las postulaciones
 * para cada vacante encontrada.
 */
async function loadRecruiterApplications() {
    const tbody = document.getElementById('recruiter-applications-table-body');
    tbody.innerHTML = '<tr><td colspan="5" style="text-align: center;"><div class="loading-spinner"></div></td></tr>';

    try {
        // Fetch all vacancies first
        const vacancies = await apiFetch('/api/vacancies');
        if (!vacancies) return;

        // Keep recruiter's vacancies (or all if admin)
        const relevantVacancies = state.userRole === 'ADMIN' 
            ? vacancies 
            : vacancies.filter(v => v.recruiterName === state.fullName);

        // Fetch applications for each vacancy
        let allApps = [];
        for (const vac of relevantVacancies) {
            const apps = await apiFetch(`/api/applications/vacancy/${vac.id}`);
            if (apps) {
                allApps = allApps.concat(apps);
            }
        }

        state.recruiterApplications = allApps;
        renderRecruiterApplications();
    } catch (e) {
        tbody.innerHTML = `<tr><td colspan="5" style="text-align: center; color: var(--danger);">Error al cargar postulaciones: ${e.message}</td></tr>`;
    }
}

/**
 * Renderiza la tabla de postulaciones para reclutadores.
 */
function renderRecruiterApplications() {
    const tbody = document.getElementById('recruiter-applications-table-body');
    if (state.recruiterApplications.length === 0) {
        tbody.innerHTML = `
            <tr>
                <td colspan="5" style="text-align: center; padding: 40px;">
                    <i data-lucide="folder-open" style="width: 40px; height: 40px; color: var(--text-muted); margin-bottom: 8px;"></i>
                    <h4>No hay postulaciones registradas en tus vacantes</h4>
                </td>
            </tr>
        `;
        lucide.createIcons();
        return;
    }

    tbody.innerHTML = state.recruiterApplications.map(app => {
        // Dropdown to update application status
        const statuses = ['PENDING', 'REVIEWING', 'INTERVIEW_SCHEDULED', 'INTERVIEWED', 'OFFERED', 'HIRED', 'REJECTED', 'WITHDRAWN'];
        const selectOptions = statuses.map(s => `
            <option value="${s}" ${app.status === s ? 'selected' : ''}>${translateAppStatus(s)}</option>
        `).join('');

        return `
            <tr>
                <td><strong>${app.candidateName}</strong></td>
                <td>${app.vacancyTitle}</td>
                <td>${formatDate(app.appliedAt)}</td>
                <td>
                    <select class="status-change-select" data-id="${app.id}" style="padding: 6px 12px; width: auto; font-size: 0.85rem;">
                        ${selectOptions}
                    </select>
                </td>
                <td>
                    <button class="btn btn-secondary btn-sm schedule-int-btn" 
                        data-id="${app.id}" 
                        data-candidate="${app.candidateName}" 
                        data-vacancy="${app.vacancyTitle}">
                        <i data-lucide="calendar"></i>
                        <span>Entrevistar</span>
                    </button>
                </td>
            </tr>
        `;
    }).join('');

    lucide.createIcons();

    // Bind event handlers
    document.querySelectorAll('.status-change-select').forEach(select => {
        select.addEventListener('change', (e) => {
            const id = e.target.getAttribute('data-id');
            const newStatus = e.target.value;
            updateApplicationStatus(id, newStatus);
        });
    });

    document.querySelectorAll('.schedule-int-btn').forEach(btn => {
        btn.addEventListener('click', (e) => {
            const id = btn.getAttribute('data-id');
            const candidate = btn.getAttribute('data-candidate');
            const vacancy = btn.getAttribute('data-vacancy');
            openScheduleInterviewModal(id, candidate, vacancy);
        });
    });
}

async function updateApplicationStatus(id, status) {
    try {
        const res = await apiFetch(`/api/applications/${id}/status?status=${status}`, {
            method: 'PATCH'
        });
        if (res) {
            showToast('Estado de postulación actualizado', 'success');
            loadRecruiterApplications();
        }
    } catch (e) {}
}

// ==========================================
// 4. INTERVIEWS TAB
// ==========================================

/**
 * Carga las entrevistas desde la API y actualiza el estado.
 */
async function loadInterviews() {
    const grid = document.getElementById('interviews-grid');
    grid.innerHTML = '<div class="loading-spinner"></div>';

    try {
        const interviews = await apiFetch('/api/interviews');
        if (interviews) {
            state.interviews = interviews;
            renderInterviews();
        }
    } catch (e) {
        grid.innerHTML = `<p class="error-msg">Error al cargar entrevistas: ${e.message}</p>`;
    }
}

function renderInterviews() {
    const grid = document.getElementById('interviews-grid');
    if (state.interviews.length === 0) {
        grid.innerHTML = `
            <div class="card" style="grid-column: 1/-1; padding: 40px; text-align: center;">
                <i data-lucide="calendar-off" style="width: 48px; height: 48px; color: var(--text-muted); margin-bottom: 12px;"></i>
                <h3>No hay entrevistas programadas</h3>
            </div>
        `;
        lucide.createIcons();
        return;
    }

    grid.innerHTML = state.interviews.map(i => {
        const isPending = i.result === 'PENDING';
        
        let resultBadgeClass = 'status-PENDING';
        let resultText = 'Pendiente';
        if (i.result === 'PASSED') { resultBadgeClass = 'status-HIRED'; resultText = 'Aprobada'; }
        if (i.result === 'FAILED') { resultBadgeClass = 'status-REJECTED'; resultText = 'Reprobada'; }
        if (i.result === 'NO_SHOW') { resultBadgeClass = 'status-WITHDRAWN'; resultText = 'No asistió'; }

        const actionBtn = isPending 
            ? `<button class="btn btn-primary btn-block btn-sm score-interview-btn" data-id="${i.id}">
                <i data-lucide="check-square"></i>
                <span>Calificar Entrevista</span>
               </button>` 
            : '';

        const obsContent = i.observations 
            ? `<div class="int-card-observations">"${i.observations}"</div>`
            : '';

        return `
            <div class="card interview-card">
                <div class="int-card-header">
                    <span class="badge ${resultBadgeClass}">${resultText}</span>
                    <span class="badge status-REVIEWING">${translateInterviewType(i.interviewType)}</span>
                </div>
                
                <div class="int-card-body">
                    <div class="int-card-row">
                        <span class="int-card-label">Candidato:</span>
                        <span class="int-card-value">${i.candidateName}</span>
                    </div>
                    <div class="int-card-row">
                        <span class="int-card-label">Entrevistador:</span>
                        <span class="int-card-value">${i.interviewerName}</span>
                    </div>
                    <div class="int-card-row">
                        <span class="int-card-label">Fecha:</span>
                        <span class="int-card-value">${formatDate(i.scheduledDate)}</span>
                    </div>
                    <div class="int-card-row">
                        <span class="int-card-label">Hora:</span>
                        <span class="int-card-value">${formatTime(i.scheduledTime)}</span>
                    </div>
                </div>

                ${obsContent}
                
                ${actionBtn}
            </div>
        `;
    }).join('');

    lucide.createIcons();

    // Bind click events
    document.querySelectorAll('.score-interview-btn').forEach(btn => {
        btn.addEventListener('click', (e) => {
            const id = e.currentTarget.getAttribute('data-id');
            openScoreInterviewModal(id);
        });
    });
}

/**
 * Traduce el tipo de entrevista a una etiqueta en español.
 */
function translateInterviewType(type) {
    const types = { 'HR': 'Recursos Humanos', 'TECHNICAL': 'Técnica', 'CULTURAL_FIT': 'Fit Cultural', 'FINAL': 'Final' };
    return types[type] || type;
}

/**
 * Formatea el tiempo para mostrar solo HH:MM.
 */
function formatTime(timeArr) {
    if (!timeArr) return 'N/A';
    if (typeof timeArr === 'string') return timeArr.slice(0, 5); // Take "HH:MM"
    if (Array.isArray(timeArr)) {
        return `${String(timeArr[0]).padStart(2, '0')}:${String(timeArr[1]).padStart(2, '0')}`;
    }
    return timeArr;
}

// ==========================================
// MODAL FORMS HANDLERS & API POSTS
// ==========================================

/**
 * Abre el modal para editar una vacante existente.
 */
async function openEditVacancyModal(id) {
    const v = state.vacancies.find(x => x.id == id);
    if (!v) return;

    document.getElementById('vacancy-modal-title').textContent = 'Editar Vacante';
    document.getElementById('vacancy-id-input').value = v.id;
    document.getElementById('vac-title').value = v.title;
    document.getElementById('vac-area').value = v.area;
    document.getElementById('vac-workmode').value = v.workMode;
    document.getElementById('vac-salary-min').value = v.salaryMin || '';
    document.getElementById('vac-salary-max').value = v.salaryMax || '';
    document.getElementById('vac-description').value = v.description;

    document.getElementById('modal-vacancy').classList.remove('hidden');
}

/**
 * Abre el modal para crear una nueva vacante.
 */
function openCreateVacancyModal() {
    document.getElementById('vacancy-modal-title').textContent = 'Crear Nueva Vacante';
    document.getElementById('vacancy-id-input').value = '';
    document.getElementById('vacancy-form').reset();
    document.getElementById('modal-vacancy').classList.remove('hidden');
}

/**
 * Envía el formulario de vacante a la API para crear o actualizar.
 */
// Handle Vacancy Submit
async function handleVacancyFormSubmit(e) {
    e.preventDefault();

    const id = document.getElementById('vacancy-id-input').value;
    const body = {
        title: document.getElementById('vac-title').value,
        description: document.getElementById('vac-description').value,
        area: document.getElementById('vac-area').value,
        workMode: document.getElementById('vac-workmode').value,
        salaryMin: document.getElementById('vac-salary-min').value ? parseFloat(document.getElementById('vac-salary-min').value) : null,
        salaryMax: document.getElementById('vac-salary-max').value ? parseFloat(document.getElementById('vac-salary-max').value) : null
    };

    const isEdit = id !== '';
    const url = isEdit ? `/api/vacancies/${id}` : '/api/vacancies';
    const method = isEdit ? 'PUT' : 'POST';

    try {
        const res = await apiFetch(url, {
            method,
            body: JSON.stringify(body)
        });
        if (res) {
            showToast(`Vacante ${isEdit ? 'actualizada' : 'creada'} exitosamente`, 'success');
            closeAllModals();
            loadVacancies();
        }
    } catch (err) {}
}

// 2. Schedule Interview Form
/**
 * Abre el modal para programar una entrevista de un candidato.
 */
async function openScheduleInterviewModal(applicationId, candidateName, vacancyTitle) {
    document.getElementById('int-application-id').value = applicationId;
    document.getElementById('int-candidate-name').value = candidateName;
    document.getElementById('int-vacancy-title').value = vacancyTitle;
    document.getElementById('interview-form').reset();

    // Set default date to tomorrow
    const tomorrow = new Date();
    tomorrow.setDate(tomorrow.getDate() + 1);
    document.getElementById('int-date').value = tomorrow.toISOString().split('T')[0];
    document.getElementById('int-time').value = '09:00';

    // Fetch interviewers list
    const select = document.getElementById('int-interviewer');
    select.innerHTML = '<option value="">Cargando entrevistadores...</option>';

    try {
        const interviewers = await apiFetch('/api/users/interviewers');
        if (interviewers) {
            state.interviewers = interviewers;
            select.innerHTML = interviewers.map(i => `
                <option value="${i.id}">${i.fullName} (${translateRole(i.role)})</option>
            `).join('');
        }
    } catch (e) {
        select.innerHTML = '<option value="">Error al cargar entrevistadores</option>';
    }

    document.getElementById('modal-schedule-interview').classList.remove('hidden');
}

/**
 * Envía el formulario de programación de entrevista a la API.
 */
async function handleInterviewFormSubmit(e) {
    e.preventDefault();

    const body = {
        applicationId: parseInt(document.getElementById('int-application-id').value),
        interviewerId: parseInt(document.getElementById('int-interviewer').value),
        scheduledDate: document.getElementById('int-date').value,
        scheduledTime: document.getElementById('int-time').value + ':00', // Format to HH:MM:SS
        interviewType: document.getElementById('int-type').value,
        observations: document.getElementById('int-observations').value
    };

    try {
        const res = await apiFetch('/api/interviews', {
            method: 'POST',
            body: JSON.stringify(body)
        });
        if (res) {
            showToast('Entrevista programada y estado de postulación actualizado', 'success');
            closeAllModals();
            loadRecruiterApplications();
        }
    } catch (err) {}
}

// 3. Score Interview Form
/**
 * Abre el modal para calificar el resultado de una entrevista.
 */
function openScoreInterviewModal(interviewId) {
    document.getElementById('res-interview-id').value = interviewId;
    document.getElementById('interview-result-form').reset();
    document.getElementById('modal-interview-result').classList.remove('hidden');
}

/**
 * Envía el resultado de la entrevista y las observaciones a la API.
 */
async function handleInterviewResultFormSubmit(e) {
    e.preventDefault();

    const id = document.getElementById('res-interview-id').value;
    const result = document.getElementById('res-status').value;
    const obs = document.getElementById('res-observations').value;

    try {
        const res = await apiFetch(`/api/interviews/${id}/result?result=${result}&observations=${encodeURIComponent(obs)}`, {
            method: 'PATCH'
        });
        if (res) {
            showToast('Entrevista calificada exitosamente', 'success');
            closeAllModals();
            loadInterviews();
        }
    } catch (err) {}
}

/**
 * Cierra todos los modales abiertos.
 */
function closeAllModals() {
    document.querySelectorAll('.modal-overlay').forEach(modal => {
        modal.classList.add('hidden');
    });
}

// ==========================================
// EVENTS LISTENERS SETUP
// ==========================================

/**
 * Configura todos los eventos de UI de la aplicación.
 */
function setupEventListeners() {
    // Auth switching UI
    document.getElementById('go-to-register').addEventListener('click', (e) => {
        e.preventDefault();
        document.getElementById('login-container').classList.add('hidden');
        document.getElementById('register-container').classList.remove('hidden');
    });

    document.getElementById('go-to-login').addEventListener('click', (e) => {
        e.preventDefault();
        document.getElementById('register-container').classList.add('hidden');
        document.getElementById('login-container').classList.remove('hidden');
    });

    // Login Form Submit
    document.getElementById('login-form').addEventListener('submit', async (e) => {
        e.preventDefault();
        const email = document.getElementById('login-email').value;
        const password = document.getElementById('login-password').value;

        try {
            const res = await apiFetch('/api/auth/login', {
                method: 'POST',
                body: JSON.stringify({ email, password })
            });

            if (res && res.token) {
                state.token = res.token;
                state.userRole = res.role;
                state.fullName = res.fullName;

                localStorage.setItem('token', res.token);
                localStorage.setItem('userRole', res.role);
                localStorage.setItem('fullName', res.fullName);

                showToast(`¡Bienvenido de nuevo, ${res.fullName}!`, 'success');
                initApp();
            }
        } catch (err) {}
    });

    // Register Form Submit
    document.getElementById('register-form').addEventListener('submit', async (e) => {
        e.preventDefault();
        const fullName = document.getElementById('register-name').value;
        const email = document.getElementById('register-email').value;
        const password = document.getElementById('register-password').value;
        const role = document.getElementById('register-role').value;

        try {
            const res = await apiFetch('/api/auth/register', {
                method: 'POST',
                body: JSON.stringify({ fullName, email, password, role })
            });

            // Upon 201 Created register success, return value will be true (not null)
            if (res) {
                showToast('Cuenta registrada exitosamente. Ya puedes iniciar sesión.', 'success');
                // Switch to login card
                document.getElementById('register-container').classList.add('hidden');
                document.getElementById('login-container').classList.remove('hidden');
                document.getElementById('login-email').value = email;
                document.getElementById('login-password').focus();
            }
        } catch (err) {}
    });

    // Logout
    document.getElementById('logout-btn').addEventListener('click', logout);

    // Filter Bar Input events
    document.getElementById('filter-search').addEventListener('input', renderVacanciesList);
    document.getElementById('filter-workmode').addEventListener('change', renderVacanciesList);

    // Open vacancy modal
    document.getElementById('btn-create-vacancy-modal').addEventListener('click', openCreateVacancyModal);

    // Bind Close buttons for all modals
    document.querySelectorAll('.btn-close-modal').forEach(btn => {
        btn.addEventListener('click', (e) => {
            e.preventDefault();
            closeAllModals();
        });
    });

    // Close modal on clicking backdrop
    document.querySelectorAll('.modal-overlay').forEach(modal => {
        modal.addEventListener('click', (e) => {
            if (e.target === modal) {
                closeAllModals();
            }
        });
    });

    // Submit modal forms
    document.getElementById('vacancy-form').addEventListener('submit', handleVacancyFormSubmit);
    document.getElementById('interview-form').addEventListener('submit', handleInterviewFormSubmit);
    document.getElementById('interview-result-form').addEventListener('submit', handleInterviewResultFormSubmit);
}
