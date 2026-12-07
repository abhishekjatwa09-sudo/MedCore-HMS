// Reports, Notifications, User Management, Audit Logs & Settings Module
window.AdminReportsModule = (() => {

    // ==================== REPORTS ====================
    async function renderReports() {
        const container = document.getElementById('mainContent');
        const [depts, docs] = await Promise.all([Api.get('/api/departments'), Api.get('/api/doctors')]);

        container.innerHTML = `
            <div class="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
                <div>
                    <h4 class="fw-bold mb-1">Hospital Reports &amp; Exports</h4>
                    <div class="text-muted small">Generate filtered DBMS reports and export CSV spreadsheets</div>
                </div>
            </div>

            <div class="card-saas p-3">
                <ul class="nav nav-pills mb-3 gap-2" id="reportTabs">
                    <li class="nav-item"><button class="nav-link active btn-sm" data-rep="patients">Patient Registrations</button></li>
                    <li class="nav-item"><button class="nav-link btn-sm" data-rep="appointments">Appointments</button></li>
                    <li class="nav-item"><button class="nav-link btn-sm" data-rep="departments">Department Workload</button></li>
                    <li class="nav-item"><button class="nav-link btn-sm" data-rep="revenue">Revenue Report</button></li>
                    <li class="nav-item"><button class="nav-link btn-sm" data-rep="pending">Pending Payments</button></li>
                </ul>

                <div id="reportFilterArea" class="bg-light p-3 rounded-3 mb-3"></div>
                <div id="reportOutputArea"></div>
            </div>
        `;

        let activeTab = 'patients';

        const loadTab = async (tab) => {
            activeTab = tab;
            document.querySelectorAll('#reportTabs .nav-link').forEach(btn => {
                btn.classList.toggle('active', btn.dataset.rep === tab);
            });
            const filterArea = document.getElementById('reportFilterArea');

            if (tab === 'patients') {
                filterArea.innerHTML = `
                    <div class="row g-2 align-items-end">
                        <div class="col-md-3"><label class="form-label small mb-1">From Date</label><input type="date" class="form-control form-control-sm" id="repStart"></div>
                        <div class="col-md-3"><label class="form-label small mb-1">To Date</label><input type="date" class="form-control form-control-sm" id="repEnd"></div>
                        <div class="col-md-6 d-flex gap-2">
                            <button class="btn btn-sm btn-primary" id="runRepBtn">Generate</button>
                            <button class="btn btn-sm btn-outline-success" id="exportRepBtn"><i class="bi bi-file-earmark-spreadsheet me-1"></i>Export CSV</button>
                        </div>
                    </div>`;
                const run = async () => {
                    const p = new URLSearchParams();
                    const s = document.getElementById('repStart').value;
                    const e = document.getElementById('repEnd').value;
                    if (s) p.append('startDate', s);
                    if (e) p.append('endDate', e);
                    const data = await Api.get(`/api/reports/patients?${p.toString()}`);
                    renderGenericTable(data, ['patientRegNo', 'fullName', 'age', 'gender', 'bloodGroup', 'phone', 'registeredDate']);
                };
                document.getElementById('runRepBtn').onclick = run;
                document.getElementById('exportRepBtn').onclick = () => {
                    const p = new URLSearchParams();
                    const s = document.getElementById('repStart').value;
                    const e = document.getElementById('repEnd').value;
                    if (s) p.append('startDate', s);
                    if (e) p.append('endDate', e);
                    Api.downloadCsv(`/api/reports/patients/export?${p.toString()}`, 'patient_registrations.csv');
                };
                await run();
            } else if (tab === 'appointments') {
                filterArea.innerHTML = `
                    <div class="row g-2 align-items-end">
                        <div class="col-md-2"><label class="form-label small mb-1">Department</label><select class="form-select form-select-sm" id="repDept"><option value="">All</option>${depts.map(d => `<option value="${d.id}">${UI.escapeHtml(d.name)}</option>`).join('')}</select></div>
                        <div class="col-md-2"><label class="form-label small mb-1">Doctor</label><select class="form-select form-select-sm" id="repDoc"><option value="">All</option>${docs.map(d => `<option value="${d.id}">${UI.escapeHtml(d.fullName)}</option>`).join('')}</select></div>
                        <div class="col-md-2"><label class="form-label small mb-1">Status</label><select class="form-select form-select-sm" id="repStatus"><option value="">All</option><option value="PENDING">PENDING</option><option value="CONFIRMED">CONFIRMED</option><option value="COMPLETED">COMPLETED</option><option value="CANCELLED">CANCELLED</option></select></div>
                        <div class="col-md-2"><label class="form-label small mb-1">From</label><input type="date" class="form-control form-control-sm" id="repStart"></div>
                        <div class="col-md-2"><label class="form-label small mb-1">To</label><input type="date" class="form-control form-control-sm" id="repEnd"></div>
                        <div class="col-md-2 d-flex gap-1">
                            <button class="btn btn-sm btn-primary" id="runRepBtn">Run</button>
                            <button class="btn btn-sm btn-outline-success" id="exportRepBtn"><i class="bi bi-download"></i> CSV</button>
                        </div>
                    </div>`;
                const getParams = () => {
                    const p = new URLSearchParams();
                    ['repDept:departmentId', 'repDoc:doctorId', 'repStatus:status', 'repStart:startDate', 'repEnd:endDate'].forEach(pair => {
                        const [elId, key] = pair.split(':');
                        const val = document.getElementById(elId).value;
                        if (val) p.append(key, val);
                    });
                    return p;
                };
                const run = async () => {
                    const data = await Api.get(`/api/reports/appointments?${getParams().toString()}`);
                    renderGenericTable(data, ['appointmentNumber', 'patientName', 'doctorName', 'departmentName', 'appointmentDate', 'appointmentTime', 'status']);
                };
                document.getElementById('runRepBtn').onclick = run;
                document.getElementById('exportRepBtn').onclick = () => Api.downloadCsv(`/api/reports/appointments/export?${getParams().toString()}`, 'appointments_report.csv');
                await run();
            } else if (tab === 'departments') {
                filterArea.innerHTML = `<div class="small text-muted">Aggregated department staffing and appointment completion statistics from MySQL.</div>`;
                const data = await Api.get('/api/reports/departments');
                renderGenericTable(data, ['code', 'name', 'headDoctorName', 'doctorCount', 'totalAppointments', 'completedAppointments', 'activeAppointments', 'cancelledAppointments']);
            } else if (tab === 'revenue') {
                filterArea.innerHTML = `
                    <div class="row g-2 align-items-end">
                        <div class="col-md-3"><label class="form-label small mb-1">From Date</label><input type="date" class="form-control form-control-sm" id="repStart"></div>
                        <div class="col-md-3"><label class="form-label small mb-1">To Date</label><input type="date" class="form-control form-control-sm" id="repEnd"></div>
                        <div class="col-md-2"><label class="form-label small mb-1">Status</label><select class="form-select form-select-sm" id="repPayStatus"><option value="">All</option><option value="PAID">PAID</option><option value="PARTIALLY_PAID">PARTIALLY_PAID</option><option value="PENDING">PENDING</option></select></div>
                        <div class="col-md-4 d-flex gap-2">
                            <button class="btn btn-sm btn-primary" id="runRepBtn">Generate</button>
                            <button class="btn btn-sm btn-outline-success" id="exportRepBtn"><i class="bi bi-file-earmark-spreadsheet me-1"></i>Export CSV</button>
                        </div>
                    </div>`;
                const getParams = () => {
                    const p = new URLSearchParams();
                    const s = document.getElementById('repStart').value;
                    const e = document.getElementById('repEnd').value;
                    const st = document.getElementById('repPayStatus').value;
                    if (s) p.append('startDate', s);
                    if (e) p.append('endDate', e);
                    if (st) p.append('paymentStatus', st);
                    return p;
                };
                const run = async () => {
                    const data = await Api.get(`/api/reports/revenue?${getParams().toString()}`);
                    renderBillingSummaryTable(data);
                };
                document.getElementById('runRepBtn').onclick = run;
                document.getElementById('exportRepBtn').onclick = () => Api.downloadCsv(`/api/reports/revenue/export?${getParams().toString()}`, 'revenue_report.csv');
                await run();
            } else if (tab === 'pending') {
                filterArea.innerHTML = `<div class="small text-muted">All outstanding patient invoices with PENDING or PARTIALLY PAID balances.</div>`;
                const data = await Api.get('/api/reports/pending-payments');
                renderBillingSummaryTable(data);
            }
        };

        document.querySelectorAll('#reportTabs .nav-link').forEach(btn => {
            btn.addEventListener('click', () => loadTab(btn.dataset.rep));
        });

        await loadTab('patients');
    }

    function renderGenericTable(summary, cols) {
        const out = document.getElementById('reportOutputArea');
        const rows = summary.rows || [];
        out.innerHTML = `
            <div class="small text-muted mb-2">Total Records: <strong>${summary.totalRecords}</strong></div>
            <div class="table-responsive">
                <table class="table table-sm table-bordered mb-0">
                    <thead><tr>${cols.map(c => `<th>${UI.escapeHtml(c.replace(/([A-Z])/g, ' $1'))}</th>`).join('')}</tr></thead>
                    <tbody>
                        ${rows.length === 0 ? `<tr><td colspan="${cols.length}" class="text-center py-3 text-muted">No records found.</td></tr>` :
                            rows.map(r => `<tr>${cols.map(c => `<td>${c.toLowerCase().includes('status') ? UI.statusBadge(r[c]) : UI.escapeHtml(r[c] ?? '')}</td>`).join('')}</tr>`).join('')}
                    </tbody>
                </table>
            </div>
        `;
    }

    function renderBillingSummaryTable(summary) {
        const out = document.getElementById('reportOutputArea');
        const rows = summary.rows || [];
        out.innerHTML = `
            <div class="row g-2 mb-3">
                <div class="col-md-3"><div class="p-2 bg-light rounded border small">Records: <strong>${summary.totalRecords}</strong></div></div>
                <div class="col-md-3"><div class="p-2 bg-light rounded border small">Total Billed: <strong>${UI.formatCurrency(summary.totalAmount)}</strong></div></div>
                <div class="col-md-3"><div class="p-2 bg-light rounded border small text-success">Collected: <strong>${UI.formatCurrency(summary.collectedAmount)}</strong></div></div>
                <div class="col-md-3"><div class="p-2 bg-light rounded border small text-danger">Pending: <strong>${UI.formatCurrency(summary.pendingAmount)}</strong></div></div>
            </div>
            <div class="table-responsive">
                <table class="table table-sm table-bordered mb-0">
                    <thead><tr><th>Bill No</th><th>Date</th><th>Patient</th><th>Total</th><th>Paid</th><th>Balance</th><th>Status</th></tr></thead>
                    <tbody>
                        ${rows.length === 0 ? `<tr><td colspan="7" class="text-center py-3 text-muted">No billing records found.</td></tr>` :
                            rows.map(r => `<tr>
                                <td class="fw-semibold">${UI.escapeHtml(r.billNumber)}</td>
                                <td>${r.billDate}</td>
                                <td>${UI.escapeHtml(r.patientName)} (${UI.escapeHtml(r.patientRegNo)})</td>
                                <td>${UI.formatCurrency(r.totalAmount)}</td>
                                <td class="text-success">${UI.formatCurrency(r.paidAmount)}</td>
                                <td class="text-danger">${UI.formatCurrency(r.remainingBalance)}</td>
                                <td>${UI.statusBadge(r.paymentStatus)}</td>
                            </tr>`).join('')}
                    </tbody>
                </table>
            </div>
        `;
    }

    // ==================== NOTIFICATIONS ====================
    async function renderNotifications() {
        const container = document.getElementById('mainContent');
        const list = await Api.get('/api/notifications');

        container.innerHTML = `
            <div class="d-flex justify-content-between align-items-center mb-3">
                <div>
                    <h4 class="fw-bold mb-1">Notifications Center</h4>
                    <div class="text-muted small">Real-time alerts for appointments, follow-ups, and pending payments</div>
                </div>
                <button class="btn btn-outline-primary btn-sm" id="markAllNotifsBtn">
                    <i class="bi bi-check2-all me-1"></i> Mark All as Read
                </button>
            </div>

            <div class="card-saas p-3">
                ${list.length === 0 ? `<p class="text-muted mb-0 text-center py-4">No notifications found.</p>` :
                    list.map(n => `
                        <div class="p-3 rounded-3 border mb-2 d-flex justify-content-between align-items-start ${n.read ? 'bg-white' : 'bg-primary bg-opacity-10 border-primary border-opacity-25'}">
                            <div>
                                <div class="d-flex align-items-center gap-2 mb-1">
                                    <span class="badge bg-secondary">${UI.escapeHtml(n.type)}</span>
                                    <strong class="small">${UI.escapeHtml(n.title)}</strong>
                                    ${!n.read ? `<span class="badge bg-danger">NEW</span>` : ''}
                                </div>
                                <div class="small text-dark">${UI.escapeHtml(n.message)}</div>
                                <div class="text-muted" style="font-size: 0.75rem;">${(n.createdAt || '').replace('T', ' ').slice(0, 16)}</div>
                            </div>
                            ${!n.read ? `<button class="btn btn-sm btn-light border" onclick="window.AdminReportsModule.markNotifRead(${n.id})">Mark read</button>` : ''}
                        </div>
                    `).join('')
                }
            </div>
        `;

        document.getElementById('markAllNotifsBtn').addEventListener('click', async () => {
            await Api.put('/api/notifications/mark-all-read');
            UI.toast('All notifications marked as read');
            window.App.refreshNotifications();
            renderNotifications();
        });
    }

    async function markNotifRead(id) {
        await Api.put(`/api/notifications/${id}/read`);
        window.App.refreshNotifications();
        renderNotifications();
    }

    // ==================== USER MANAGEMENT (ADMIN) ====================
    async function renderUsers() {
        const container = document.getElementById('mainContent');
        const users = await Api.get('/api/users');

        container.innerHTML = `
            <div class="d-flex justify-content-between align-items-center mb-3">
                <div>
                    <h4 class="fw-bold mb-1">User &amp; Role Management</h4>
                    <div class="text-muted small">Admin-controlled staff accounts and role-based permissions</div>
                </div>
                <button class="btn btn-primary" id="createUserBtn"><i class="bi bi-person-plus me-1"></i> Create User</button>
            </div>

            <div class="card-saas p-3">
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead>
                            <tr><th>ID</th><th>Username</th><th>Full Name</th><th>Email &amp; Phone</th><th>Role</th><th>Status</th><th class="text-end">Action</th></tr>
                        </thead>
                        <tbody>
                            ${users.map(u => `
                                <tr>
                                    <td>#${u.id}</td>
                                    <td class="fw-semibold">${UI.escapeHtml(u.username)}</td>
                                    <td>${UI.escapeHtml(u.fullName)}</td>
                                    <td>
                                        <div class="small">${UI.escapeHtml(u.email)}</div>
                                        <div class="small text-muted">${UI.escapeHtml(u.phone || '—')}</div>
                                    </td>
                                    <td><span class="badge bg-dark bg-opacity-10 text-dark">${UI.escapeHtml(u.role)}</span></td>
                                    <td>${UI.statusBadge(u.active ? 'ACTIVE' : 'INACTIVE')}</td>
                                    <td class="text-end">
                                        <button class="btn btn-sm btn-outline-${u.active ? 'warning' : 'success'}" onclick="window.AdminReportsModule.toggleUser(${u.id})">
                                            ${u.active ? 'Deactivate' : 'Activate'}
                                        </button>
                                    </td>
                                </tr>
                            `).join('')}
                        </tbody>
                    </table>
                </div>
            </div>
        `;

        document.getElementById('createUserBtn').addEventListener('click', openCreateUserModal);
    }

    function openCreateUserModal() {
        const html = `
            <form id="createUserForm">
                <div class="row g-3">
                    <div class="col-md-6"><label class="form-label small fw-semibold">Full Name *</label><input type="text" class="form-control" id="uFullName" required></div>
                    <div class="col-md-6"><label class="form-label small fw-semibold">Username *</label><input type="text" class="form-control" id="uUsername" minlength="3" required></div>
                    <div class="col-md-6"><label class="form-label small fw-semibold">Email *</label><input type="email" class="form-control" id="uEmail" required></div>
                    <div class="col-md-6"><label class="form-label small fw-semibold">Phone</label><input type="text" class="form-control" id="uPhone"></div>
                    <div class="col-md-6"><label class="form-label small fw-semibold">Password *</label><input type="password" class="form-control" id="uPassword" minlength="6" required></div>
                    <div class="col-md-6">
                        <label class="form-label small fw-semibold">Role *</label>
                        <select class="form-select" id="uRole" required>
                            <option value="ROLE_DOCTOR">Doctor (ROLE_DOCTOR)</option>
                            <option value="ROLE_RECEPTIONIST">Receptionist (ROLE_RECEPTIONIST)</option>
                            <option value="ROLE_ADMIN">Administrator (ROLE_ADMIN)</option>
                        </select>
                    </div>
                </div>
                <div class="mt-4 d-flex justify-content-end gap-2">
                    <button type="button" class="btn btn-light" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn btn-primary">Create Account</button>
                </div>
            </form>
        `;
        UI.openModal('Create Staff Account', html);
        document.getElementById('createUserForm').addEventListener('submit', async (e) => {
            e.preventDefault();
            try {
                await Api.post('/api/users', {
                    fullName: document.getElementById('uFullName').value.trim(),
                    username: document.getElementById('uUsername').value.trim(),
                    email: document.getElementById('uEmail').value.trim(),
                    phone: document.getElementById('uPhone').value.trim(),
                    password: document.getElementById('uPassword').value,
                    roleName: document.getElementById('uRole').value
                });
                UI.toast('User account created');
                UI.closeModal();
                renderUsers();
            } catch (err) {
                UI.toast(err.message, 'danger');
            }
        });
    }

    async function toggleUser(id) {
        try {
            await Api.put(`/api/users/${id}/toggle-status`);
            UI.toast('User account status updated');
            renderUsers();
        } catch (err) {
            UI.toast(err.message, 'danger');
        }
    }

    // ==================== AUDIT LOGS (ADMIN) ====================
    async function renderAuditLogs() {
        const container = document.getElementById('mainContent');
        const logs = await Api.get('/api/audit-logs');

        container.innerHTML = `
            <div class="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
                <div>
                    <h4 class="fw-bold mb-1">System Audit Logs</h4>
                    <div class="text-muted small">Immutable trail of authentication, clinical, billing, and administrative actions</div>
                </div>
                <div class="d-flex gap-2">
                    <select class="form-select form-select-sm" id="auditModuleFilter" style="width: 180px;">
                        <option value="">All Modules</option>
                        <option value="AUTH">AUTH</option>
                        <option value="PATIENT">PATIENT</option>
                        <option value="DOCTOR">DOCTOR</option>
                        <option value="DEPARTMENT">DEPARTMENT</option>
                        <option value="APPOINTMENT">APPOINTMENT</option>
                        <option value="MEDICAL_RECORD">MEDICAL_RECORD</option>
                        <option value="PRESCRIPTION">PRESCRIPTION</option>
                        <option value="BILLING">BILLING</option>
                        <option value="USER_MANAGEMENT">USER_MANAGEMENT</option>
                        <option value="AI_ANALYTICS">AI_ANALYTICS</option>
                    </select>
                </div>
            </div>

            <div class="card-saas p-3">
                <div class="table-responsive">
                    <table class="table table-sm table-hover align-middle mb-0">
                        <thead>
                            <tr><th>Timestamp</th><th>User</th><th>Role</th><th>Module</th><th>Action</th><th>Ref</th><th>Details</th><th>IP</th></tr>
                        </thead>
                        <tbody id="auditLogsBody"></tbody>
                    </table>
                </div>
            </div>
        `;

        const renderRows = (list) => {
            const tbody = document.getElementById('auditLogsBody');
            tbody.innerHTML = list.length === 0 ? `<tr><td colspan="8" class="text-center py-4 text-muted">No audit logs found.</td></tr>` :
                list.map(l => `
                    <tr>
                        <td class="small text-nowrap">${(l.timestamp || '').replace('T', ' ').slice(0, 19)}</td>
                        <td class="fw-semibold small">${UI.escapeHtml(l.username)}</td>
                        <td class="small">${UI.escapeHtml(l.role)}</td>
                        <td><span class="badge bg-info bg-opacity-10 text-info">${UI.escapeHtml(l.module)}</span></td>
                        <td><span class="badge bg-light text-dark border">${UI.escapeHtml(l.action)}</span></td>
                        <td class="small text-primary">${UI.escapeHtml(l.recordReference || '—')}</td>
                        <td class="small">${UI.escapeHtml(l.details || '')}</td>
                        <td class="small text-muted">${UI.escapeHtml(l.ipAddress || '')}</td>
                    </tr>
                `).join('');
        };

        renderRows(logs);

        document.getElementById('auditModuleFilter').addEventListener('change', async (e) => {
            const mod = e.target.value;
            const filtered = mod ? await Api.get(`/api/audit-logs/module/${mod}`) : await Api.get('/api/audit-logs');
            renderRows(filtered);
        });
    }

    // ==================== SETTINGS ====================
    async function renderSettings() {
        const container = document.getElementById('mainContent');
        const profile = await Api.get('/api/auth/me');

        container.innerHTML = `
            <h4 class="fw-bold mb-1">Account &amp; System Settings</h4>
            <div class="text-muted small mb-4">Manage your profile information, security password, and inspect AI service status</div>

            <div class="row g-4">
                <div class="col-lg-6">
                    <div class="card-saas p-4 h-100">
                        <h6 class="fw-bold mb-3"><i class="bi bi-person-badge me-2 text-primary"></i>My Profile</h6>
                        <table class="table table-sm table-borderless mb-0">
                            <tr><td class="text-muted" style="width:140px;">Full Name</td><td class="fw-semibold">${UI.escapeHtml(profile.fullName)}</td></tr>
                            <tr><td class="text-muted">Username</td><td class="fw-semibold">${UI.escapeHtml(profile.username)}</td></tr>
                            <tr><td class="text-muted">Email</td><td>${UI.escapeHtml(profile.email)}</td></tr>
                            <tr><td class="text-muted">Phone</td><td>${UI.escapeHtml(profile.phone || 'Not set')}</td></tr>
                            <tr><td class="text-muted">Assigned Role</td><td><span class="badge bg-primary">${UI.escapeHtml(profile.role)}</span></td></tr>
                            <tr><td class="text-muted">Account Status</td><td>${UI.statusBadge(profile.active ? 'ACTIVE' : 'INACTIVE')}</td></tr>
                        </table>
                    </div>
                </div>

                <div class="col-lg-6">
                    <div class="card-saas p-4 h-100">
                        <h6 class="fw-bold mb-3"><i class="bi bi-key me-2 text-warning"></i>Change Password</h6>
                        <form id="changePasswordForm">
                            <div class="mb-3">
                                <label class="form-label small fw-semibold">Current Password *</label>
                                <input type="password" class="form-control" id="oldPass" required>
                            </div>
                            <div class="mb-3">
                                <label class="form-label small fw-semibold">New Password (min 6 chars) *</label>
                                <input type="password" class="form-control" id="newPass" minlength="6" required>
                            </div>
                            <div class="mb-3">
                                <label class="form-label small fw-semibold">Confirm New Password *</label>
                                <input type="password" class="form-control" id="confirmPass" minlength="6" required>
                            </div>
                            <button type="submit" class="btn btn-primary">Update Password</button>
                        </form>
                    </div>
                </div>
            </div>
        `;

        document.getElementById('changePasswordForm').addEventListener('submit', async (e) => {
            e.preventDefault();
            const oldPassword = document.getElementById('oldPass').value;
            const newPassword = document.getElementById('newPass').value;
            const confirmPass = document.getElementById('confirmPass').value;

            if (newPassword !== confirmPass) {
                UI.toast('New passwords do not match', 'warning');
                return;
            }
            try {
                await Api.post('/api/auth/change-password', { oldPassword, newPassword });
                UI.toast('Password changed successfully');
                e.target.reset();
            } catch (err) {
                UI.toast(err.message, 'danger');
            }
        });
    }

    return { renderReports, renderNotifications, markNotifRead, renderUsers, toggleUser, renderAuditLogs, renderSettings };
})();
