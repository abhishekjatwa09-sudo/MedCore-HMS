// Main Application Shell, Router, Global Search & Notifications
window.App = (() => {
    let currentPage = 'dashboard';

    const pageTitles = {
        'dashboard': 'Dashboard & Analytics',
        'patients': 'Patients Directory',
        'add-patient': 'Add / Edit Patient',
        'doctors': 'Doctors Directory',
        'departments': 'Departments',
        'appointments': 'Appointments',
        'medical-records': 'Medical Records',
        'prescriptions': 'Prescriptions',
        'billing': 'Billing & Invoices',
        'payments': 'Payments Ledger',
        'reports': 'Reports & Exports',
        'notifications': 'Notifications',
        'users': 'User Management',
        'audit-logs': 'Audit Logs',
        'settings': 'Settings'
    };

    function init() {
        bindLoginEvents();
        bindShellEvents();

        if (AuthStore.getToken() && AuthStore.getUser()) {
            showApp();
        } else {
            showLogin();
        }
    }

    function bindLoginEvents() {
        document.getElementById('toggleLoginPassword').addEventListener('click', () => {
            const inp = document.getElementById('loginPassword');
            inp.type = inp.type === 'password' ? 'text' : 'password';
        });

        document.querySelectorAll('.quick-login-btn').forEach(btn => {
            btn.addEventListener('click', () => {
                document.getElementById('loginUsername').value = btn.dataset.u;
                document.getElementById('loginPassword').value = btn.dataset.p;
            });
        });

        document.getElementById('loginForm').addEventListener('submit', async (e) => {
            e.preventDefault();
            const username = document.getElementById('loginUsername').value.trim();
            const password = document.getElementById('loginPassword').value;
            try {
                const data = await Api.post('/api/auth/login', { username, password });
                AuthStore.setSession(data);
                UI.toast(`Welcome, ${data.fullName}!`);
                showApp();
            } catch (err) {
                UI.toast(err.message, 'danger');
            }
        });
    }

    function bindShellEvents() {
        document.querySelectorAll('.nav-item-link').forEach(btn => {
            btn.addEventListener('click', () => {
                navigate(btn.dataset.page);
                document.getElementById('sidebar').classList.remove('open');
            });
        });

        document.getElementById('openSidebarBtn').addEventListener('click', () => {
            document.getElementById('sidebar').classList.add('open');
        });
        document.getElementById('closeSidebarBtn').addEventListener('click', () => {
            document.getElementById('sidebar').classList.remove('open');
        });

        const doLogout = async () => {
            try {
                await Api.post('/api/auth/logout', {}, { loader: false });
            } catch { /* ignore */ }
            AuthStore.clear();
            showLogin();
            UI.toast('Signed out successfully', 'info');
        };

        document.getElementById('logoutBtn').addEventListener('click', doLogout);
        document.getElementById('topbarLogoutBtn').addEventListener('click', doLogout);

        document.getElementById('topbarMarkAllReadBtn').addEventListener('click', async () => {
            await Api.put('/api/notifications/mark-all-read', null, { loader: false });
            refreshNotifications();
        });

        // Global Search
        const searchInput = document.getElementById('globalSearchInput');
        const resultsBox = document.getElementById('globalSearchResults');
        let searchTimer;

        searchInput.addEventListener('input', () => {
            clearTimeout(searchTimer);
            const q = searchInput.value.trim();
            if (!q) {
                resultsBox.classList.add('d-none');
                return;
            }
            searchTimer = setTimeout(async () => {
                try {
                    const data = await Api.get(`/api/reports/search?query=${encodeURIComponent(q)}`, { loader: false });
                    renderGlobalSearchResults(data);
                } catch {
                    resultsBox.classList.add('d-none');
                }
            }, 300);
        });

        document.addEventListener('click', (e) => {
            if (!e.target.closest('.global-search-box')) {
                resultsBox.classList.add('d-none');
            }
        });
    }

    function renderGlobalSearchResults(data) {
        const box = document.getElementById('globalSearchResults');
        const patients = data.patients || [];
        const doctors = data.doctors || [];
        const appts = data.appointments || [];

        if (!patients.length && !doctors.length && !appts.length) {
            box.innerHTML = `<div class="p-2 text-muted small">No matches found.</div>`;
            box.classList.remove('d-none');
            return;
        }

        let html = '';
        if (patients.length) {
            html += `<div class="px-2 py-1 small fw-bold text-muted bg-light rounded">Patients</div>`;
            html += patients.slice(0, 5).map(p => `
                <button class="btn btn-sm btn-link text-start text-decoration-none w-100 text-dark d-block" onclick="document.getElementById('globalSearchResults').classList.add('d-none'); window.PatientsModule.openProfile(${p.id})">
                    <strong>${UI.escapeHtml(p.fullName)}</strong> <span class="text-muted">(${UI.escapeHtml(p.patientRegNo)})</span>
                </button>
            `).join('');
        }
        if (doctors.length) {
            html += `<div class="px-2 py-1 small fw-bold text-muted bg-light rounded mt-1">Doctors</div>`;
            html += doctors.slice(0, 5).map(d => `
                <button class="btn btn-sm btn-link text-start text-decoration-none w-100 text-dark d-block" onclick="document.getElementById('globalSearchResults').classList.add('d-none'); window.App.navigate('doctors')">
                    <strong>${UI.escapeHtml(d.fullName)}</strong> <span class="text-muted">— ${UI.escapeHtml(d.departmentName)}</span>
                </button>
            `).join('');
        }
        if (appts.length) {
            html += `<div class="px-2 py-1 small fw-bold text-muted bg-light rounded mt-1">Appointments</div>`;
            html += appts.slice(0, 5).map(a => `
                <button class="btn btn-sm btn-link text-start text-decoration-none w-100 text-dark d-block" onclick="document.getElementById('globalSearchResults').classList.add('d-none'); window.App.navigate('appointments')">
                    <strong>${UI.escapeHtml(a.appointmentNumber)}</strong> — ${UI.escapeHtml(a.patientName)} (${a.appointmentDate})
                </button>
            `).join('');
        }

        box.innerHTML = html;
        box.classList.remove('d-none');
    }

    function showLogin() {
        document.getElementById('loginView').classList.remove('d-none');
        document.getElementById('appShell').classList.add('d-none');
    }

    function showApp() {
        const user = AuthStore.getUser();
        document.getElementById('loginView').classList.add('d-none');
        document.getElementById('appShell').classList.remove('d-none');

        document.getElementById('topbarUserName').textContent = user.fullName || user.username;
        document.getElementById('topbarUserRole').textContent = user.role.replace('ROLE_', '');
        document.getElementById('userAvatar').textContent = (user.fullName || user.username || 'U').charAt(0).toUpperCase();

        // Enforce role-based sidebar visibility
        document.querySelectorAll('#sidebarNav [data-roles]').forEach(el => {
            const allowed = el.dataset.roles.split(',');
            el.classList.toggle('d-none', !allowed.includes(user.role));
        });

        refreshNotifications();
        navigate('dashboard');
    }

    async function refreshNotifications() {
        try {
            const [unreadCount, recent] = await Promise.all([
                Api.get('/api/notifications/unread-count', { loader: false }),
                Api.get('/api/notifications', { loader: false })
            ]);

            const topBadge = document.getElementById('topbarNotifBadge');
            const sideBadge = document.getElementById('sidebarNotifBadge');
            if (unreadCount > 0) {
                topBadge.textContent = unreadCount;
                sideBadge.textContent = unreadCount;
                topBadge.classList.remove('d-none');
                sideBadge.classList.remove('d-none');
            } else {
                topBadge.classList.add('d-none');
                sideBadge.classList.add('d-none');
            }

            const listEl = document.getElementById('topbarNotifList');
            if (!recent.length) {
                listEl.innerHTML = `<div class="p-3 text-center text-muted small">No notifications</div>`;
            } else {
                listEl.innerHTML = recent.slice(0, 6).map(n => `
                    <div class="p-2 border-bottom small ${n.read ? '' : 'bg-light fw-semibold'}">
                        <div class="text-primary" style="font-size:0.75rem;">${UI.escapeHtml(n.title)}</div>
                        <div class="text-truncate">${UI.escapeHtml(n.message)}</div>
                    </div>
                `).join('');
            }
        } catch { /* silent */ }
    }

    function setPageTitle(title) {
        document.getElementById('pageTitle').textContent = title;
    }

    async function navigate(page) {
        currentPage = page;
        setPageTitle(pageTitles[page] || 'MedCore HMS');

        document.querySelectorAll('.nav-item-link').forEach(btn => {
            btn.classList.toggle('active', btn.dataset.page === page);
        });

        try {
            switch (page) {
                case 'dashboard': await window.DashboardModule.render(); break;
                case 'patients': await window.PatientsModule.renderList(); break;
                case 'add-patient': await window.PatientsModule.renderForm(); break;
                case 'doctors': await window.DoctorsDeptModule.renderDoctors(); break;
                case 'departments': await window.DoctorsDeptModule.renderDepartments(); break;
                case 'appointments': await window.AppointmentsModule.render(); break;
                case 'medical-records': await window.ClinicalModule.renderMedicalRecords(); break;
                case 'prescriptions': await window.ClinicalModule.renderPrescriptions(); break;
                case 'billing': await window.BillingModule.renderBilling(); break;
                case 'payments': await window.BillingModule.renderPayments(); break;
                case 'reports': await window.AdminReportsModule.renderReports(); break;
                case 'notifications': await window.AdminReportsModule.renderNotifications(); break;
                case 'users': await window.AdminReportsModule.renderUsers(); break;
                case 'audit-logs': await window.AdminReportsModule.renderAuditLogs(); break;
                case 'settings': await window.AdminReportsModule.renderSettings(); break;
                default: await window.DashboardModule.render();
            }
        } catch (err) {
            document.getElementById('mainContent').innerHTML = `
                <div class="alert alert-danger">
                    <i class="bi bi-exclamation-triangle me-2"></i>Error loading page: ${UI.escapeHtml(err.message)}
                </div>`;
        }
    }

    function refreshCurrentPage() {
        navigate(currentPage);
    }

    document.addEventListener('DOMContentLoaded', init);

    return { navigate, refreshCurrentPage, setPageTitle, showLogin, refreshNotifications };
})();
