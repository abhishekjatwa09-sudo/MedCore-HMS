// Doctors & Departments Management Module
window.DoctorsDeptModule = (() => {
    let cachedDoctors = [];
    let cachedDepartments = [];

    async function renderDoctors() {
        const container = document.getElementById('mainContent');
        const isAdmin = AuthStore.hasRole('ROLE_ADMIN');
        const canAvailability = AuthStore.hasRole('ROLE_ADMIN', 'ROLE_DOCTOR');

        const [doctors, departments] = await Promise.all([
            Api.get('/api/doctors'),
            Api.get('/api/departments')
        ]);
        cachedDoctors = doctors;
        cachedDepartments = departments;

        container.innerHTML = `
            <div class="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
                <div>
                    <h4 class="fw-bold mb-1">Doctors Directory</h4>
                    <div class="text-muted small">Medical specialists, consultation fees, and weekly slot schedules</div>
                </div>
                ${isAdmin ? `<button class="btn btn-primary" id="addDoctorBtn"><i class="bi bi-plus-circle me-1"></i> Add Doctor</button>` : ''}
            </div>

            <div class="card-saas p-3 mb-3">
                <div class="row g-2">
                    <div class="col-md-5">
                        <input type="text" class="form-control" id="docSearchInput" placeholder="Search doctor by name or specialization...">
                    </div>
                    <div class="col-md-4">
                        <select class="form-select" id="docDeptFilter">
                            <option value="">All Departments</option>
                            ${departments.map(d => `<option value="${d.id}">${UI.escapeHtml(d.name)}</option>`).join('')}
                        </select>
                    </div>
                </div>
            </div>

            <div class="card-saas p-3">
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead>
                            <tr>
                                <th>Code</th>
                                <th>Doctor Name</th>
                                <th>Department</th>
                                <th>Qualification &amp; Exp</th>
                                <th>Fee</th>
                                <th>Availability</th>
                                <th>Status</th>
                                <th class="text-end">Actions</th>
                            </tr>
                        </thead>
                        <tbody id="doctorsTableBody"></tbody>
                    </table>
                </div>
            </div>
        `;

        renderDoctorRows(doctors, isAdmin, canAvailability);

        const applyFilter = () => {
            const q = document.getElementById('docSearchInput').value.trim().toLowerCase();
            const deptId = document.getElementById('docDeptFilter').value;
            const filtered = cachedDoctors.filter(d => {
                const matchText = !q || d.fullName.toLowerCase().includes(q) || d.specialization.toLowerCase().includes(q);
                const matchDept = !deptId || String(d.departmentId) === deptId;
                return matchText && matchDept;
            });
            renderDoctorRows(filtered, isAdmin, canAvailability);
        };

        document.getElementById('docSearchInput').addEventListener('input', applyFilter);
        document.getElementById('docDeptFilter').addEventListener('change', applyFilter);

        if (isAdmin) {
            document.getElementById('addDoctorBtn').addEventListener('click', () => openDoctorModal(null));
        }
    }

    function renderDoctorRows(list, isAdmin, canAvailability) {
        const tbody = document.getElementById('doctorsTableBody');
        if (!list.length) {
            tbody.innerHTML = `<tr><td colspan="8" class="text-center py-4 text-muted">No doctors found.</td></tr>`;
            return;
        }
        tbody.innerHTML = list.map(d => `
            <tr>
                <td><span class="fw-semibold text-primary">${UI.escapeHtml(d.doctorCode)}</span></td>
                <td>
                    <div class="fw-semibold">${UI.escapeHtml(d.fullName)}</div>
                    <div class="small text-muted">${UI.escapeHtml(d.email)} • ${UI.escapeHtml(d.phone)}</div>
                </td>
                <td>
                    <div>${UI.escapeHtml(d.departmentName)}</div>
                    <div class="small text-muted">${UI.escapeHtml(d.specialization)}</div>
                </td>
                <td>
                    <div class="small">${UI.escapeHtml(d.qualification)}</div>
                    <div class="small text-muted">${d.experienceYears} yrs exp • ${UI.escapeHtml(d.roomNumber || 'OPD')}</div>
                </td>
                <td class="fw-semibold">${UI.formatCurrency(d.consultationFee)}</td>
                <td class="small">${UI.escapeHtml(d.availableDays || '')}</td>
                <td>${UI.statusBadge(d.active ? 'ACTIVE' : 'INACTIVE')}</td>
                <td class="text-end text-nowrap">
                    <button class="btn btn-sm btn-outline-info me-1" onclick="window.DoctorsDeptModule.viewDoctorHistory(${d.id}, '${UI.escapeHtml(d.fullName)}')" title="Appointments">
                        <i class="bi bi-calendar3"></i>
                    </button>
                    ${canAvailability ? `
                        <button class="btn btn-sm btn-outline-primary me-1" onclick="window.DoctorsDeptModule.openAvailabilityModal(${d.id}, '${UI.escapeHtml(d.fullName)}')" title="Schedule Slots">
                            <i class="bi bi-clock"></i>
                        </button>
                    ` : ''}
                    ${isAdmin ? `
                        <button class="btn btn-sm btn-outline-secondary me-1" onclick="window.DoctorsDeptModule.openDoctorModal(${d.id})" title="Edit">
                            <i class="bi bi-pencil"></i>
                        </button>
                        <button class="btn btn-sm btn-outline-${d.active ? 'warning' : 'success'}" onclick="window.DoctorsDeptModule.toggleDoctorStatus(${d.id})" title="Toggle Active">
                            <i class="bi bi-power"></i>
                        </button>
                    ` : ''}
                </td>
            </tr>
        `).join('');
    }

    async function openDoctorModal(doctorId) {
        const doc = doctorId ? cachedDoctors.find(x => x.id === doctorId) : null;
        if (!cachedDepartments.length) {
            cachedDepartments = await Api.get('/api/departments');
        }

        const bodyHtml = `
            <form id="doctorForm">
                <div class="row g-3">
                    <div class="col-md-6">
                        <label class="form-label small fw-semibold">Full Name *</label>
                        <input type="text" class="form-control" id="docName" value="${UI.escapeHtml(doc?.fullName || '')}" required>
                    </div>
                    <div class="col-md-6">
                        <label class="form-label small fw-semibold">Department *</label>
                        <select class="form-select" id="docDept" required>
                            ${cachedDepartments.map(d => `<option value="${d.id}" ${doc?.departmentId === d.id ? 'selected' : ''}>${UI.escapeHtml(d.name)}</option>`).join('')}
                        </select>
                    </div>
                    <div class="col-md-6">
                        <label class="form-label small fw-semibold">Email *</label>
                        <input type="email" class="form-control" id="docEmail" value="${UI.escapeHtml(doc?.email || '')}" required>
                    </div>
                    <div class="col-md-6">
                        <label class="form-label small fw-semibold">Phone *</label>
                        <input type="tel" inputmode="numeric" class="form-control" id="docPhone" placeholder="10-digit mobile (0-9)" value="${UI.escapeHtml(doc?.phone || '')}" required>
                        <div class="invalid-feedback">Mobile number must contain exactly 10 digits.</div>
                    </div>
                    <div class="col-md-6">
                        <label class="form-label small fw-semibold">Specialization *</label>
                        <input type="text" class="form-control" id="docSpec" value="${UI.escapeHtml(doc?.specialization || '')}" required>
                    </div>
                    <div class="col-md-6">
                        <label class="form-label small fw-semibold">Qualification *</label>
                        <input type="text" class="form-control" id="docQual" value="${UI.escapeHtml(doc?.qualification || '')}" placeholder="e.g. MBBS, MD" required>
                    </div>
                    <div class="col-md-4">
                        <label class="form-label small fw-semibold">Experience (Years)</label>
                        <input type="number" class="form-control" id="docExp" min="0" value="${doc?.experienceYears ?? 0}" required>
                    </div>
                    <div class="col-md-4">
                        <label class="form-label small fw-semibold">Consultation Fee (Rs.) *</label>
                        <input type="number" step="0.01" class="form-control" id="docFee" value="${doc?.consultationFee ?? 500}" required>
                    </div>
                    <div class="col-md-4">
                        <label class="form-label small fw-semibold">Room Number</label>
                        <input type="text" class="form-control" id="docRoom" value="${UI.escapeHtml(doc?.roomNumber || '')}">
                    </div>
                    <div class="col-12">
                        <label class="form-label small fw-semibold">Available Days</label>
                        <input type="text" class="form-control" id="docDays" value="${UI.escapeHtml(doc?.availableDays || 'Monday,Tuesday,Wednesday,Thursday,Friday')}">
                    </div>
                </div>
                <div class="mt-4 d-flex justify-content-end gap-2">
                    <button type="button" class="btn btn-light" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn btn-primary">${doc ? 'Update Doctor' : 'Register Doctor'}</button>
                </div>
            </form>
        `;

        UI.openModal(doc ? 'Edit Doctor Profile' : 'Add New Doctor', bodyHtml);
        document.getElementById('doctorForm').addEventListener('submit', async (e) => {
            e.preventDefault();
            const docPhoneInput = document.getElementById('docPhone');
            const docPhoneVal = docPhoneInput.value.trim();
            if (!/^[0-9]{10}$/.test(docPhoneVal)) {
                docPhoneInput.classList.add('is-invalid');
                docPhoneInput.focus();
                UI.toast('Mobile number must contain exactly 10 digits.', 'danger');
                return;
            }
            docPhoneInput.classList.remove('is-invalid');

            const payload = {
                doctorCode: doc?.doctorCode || null,
                fullName: document.getElementById('docName').value.trim(),
                departmentId: Number(document.getElementById('docDept').value),
                email: document.getElementById('docEmail').value.trim(),
                phone: docPhoneVal,
                specialization: document.getElementById('docSpec').value.trim(),
                qualification: document.getElementById('docQual').value.trim(),
                experienceYears: Number(document.getElementById('docExp').value),
                consultationFee: Number(document.getElementById('docFee').value),
                roomNumber: document.getElementById('docRoom').value.trim(),
                availableDays: document.getElementById('docDays').value.trim(),
                active: doc ? doc.active : true
            };
            try {
                if (doc) {
                    await Api.put(`/api/doctors/${doc.id}`, payload);
                    UI.toast('Doctor updated successfully');
                } else {
                    await Api.post('/api/doctors', payload);
                    UI.toast('Doctor added successfully');
                }
                UI.closeModal();
                renderDoctors();
            } catch (err) {
                UI.toast(err.message, 'danger');
            }
        });
    }

    async function toggleDoctorStatus(id) {
        try {
            await Api.put(`/api/doctors/${id}/toggle-status`);
            UI.toast('Doctor status updated');
            renderDoctors();
        } catch (err) {
            UI.toast(err.message, 'danger');
        }
    }

    async function viewDoctorHistory(doctorId, doctorName) {
        const appts = await Api.get(`/api/appointments/doctor/${doctorId}`);
        const html = appts.length === 0
            ? `<p class="text-muted mb-0">No appointments recorded for ${UI.escapeHtml(doctorName)}.</p>`
            : `<div class="table-responsive"><table class="table table-sm mb-0"><thead><tr><th>Appt No</th><th>Date</th><th>Time</th><th>Patient</th><th>Status</th><th>Reason</th></tr></thead><tbody>
                ${appts.map(a => `<tr>
                    <td class="fw-semibold">${UI.escapeHtml(a.appointmentNumber)}</td>
                    <td>${a.appointmentDate}</td>
                    <td>${a.appointmentTime}</td>
                    <td>${UI.escapeHtml(a.patientName)}</td>
                    <td>${UI.statusBadge(a.status)}</td>
                    <td>${UI.escapeHtml(a.reason || '')}</td>
                </tr>`).join('')}
            </tbody></table></div>`;
        UI.openModal(`Appointment History — ${doctorName}`, html);
    }

    async function openAvailabilityModal(doctorId, doctorName) {
        const slots = await Api.get(`/api/doctors/${doctorId}/availabilities`);
        const days = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY'];

        const html = `
            <div class="mb-3">
                <h6 class="fw-bold small text-uppercase text-muted">Existing Weekly Schedules</h6>
                <div id="availListBox">
                    ${slots.length === 0 ? `<p class="text-muted small">No custom schedules configured (system defaults to 09:00–13:00).</p>` : `
                        <table class="table table-sm mb-0">
                            <thead><tr><th>Day</th><th>Start</th><th>End</th><th>Slot Interval</th><th></th></tr></thead>
                            <tbody>
                                ${slots.map(s => `<tr>
                                    <td class="fw-semibold">${s.dayOfWeek}</td>
                                    <td>${s.startTime}</td>
                                    <td>${s.endTime}</td>
                                    <td>${s.slotDurationMinutes} mins</td>
                                    <td class="text-end"><button class="btn btn-sm btn-outline-danger" onclick="window.DoctorsDeptModule.deleteAvailability(${s.id}, ${doctorId}, '${UI.escapeHtml(doctorName)}')"><i class="bi bi-trash"></i></button></td>
                                </tr>`).join('')}
                            </tbody>
                        </table>
                    `}
                </div>
            </div>
            <hr>
            <h6 class="fw-bold small text-uppercase text-muted mb-2">Add New Schedule Window</h6>
            <form id="addAvailForm" class="row g-2 align-items-end">
                <div class="col-md-3">
                    <label class="form-label small">Day</label>
                    <select class="form-select form-select-sm" id="availDay">
                        ${days.map(d => `<option value="${d}">${d}</option>`).join('')}
                    </select>
                </div>
                <div class="col-md-3">
                    <label class="form-label small">Start Time</label>
                    <input type="time" class="form-control form-control-sm" id="availStart" value="09:00" required>
                </div>
                <div class="col-md-3">
                    <label class="form-label small">End Time</label>
                    <input type="time" class="form-control form-control-sm" id="availEnd" value="13:00" required>
                </div>
                <div class="col-md-3">
                    <label class="form-label small">Slot (mins)</label>
                    <select class="form-select form-select-sm" id="availDur">
                        <option value="15">15 mins</option>
                        <option value="20">20 mins</option>
                        <option value="30" selected>30 mins</option>
                        <option value="45">45 mins</option>
                        <option value="60">60 mins</option>
                    </select>
                </div>
                <div class="col-12 mt-3 text-end">
                    <button type="submit" class="btn btn-primary btn-sm"><i class="bi bi-plus-circle me-1"></i> Add Window</button>
                </div>
            </form>
        `;

        UI.openModal(`Availability Schedule — ${doctorName}`, html);
        document.getElementById('addAvailForm').addEventListener('submit', async (e) => {
            e.preventDefault();
            try {
                await Api.post(`/api/doctors/${doctorId}/availabilities`, {
                    dayOfWeek: document.getElementById('availDay').value,
                    startTime: document.getElementById('availStart').value,
                    endTime: document.getElementById('availEnd').value,
                    slotDurationMinutes: Number(document.getElementById('availDur').value)
                });
                UI.toast('Schedule slot added');
                openAvailabilityModal(doctorId, doctorName);
            } catch (err) {
                UI.toast(err.message, 'danger');
            }
        });
    }

    async function deleteAvailability(availId, doctorId, doctorName) {
        try {
            await Api.del(`/api/doctors/availabilities/${availId}`);
            UI.toast('Schedule slot removed');
            openAvailabilityModal(doctorId, doctorName);
        } catch (err) {
            UI.toast(err.message, 'danger');
        }
    }

    // ==================== DEPARTMENTS ====================
    async function renderDepartments() {
        const container = document.getElementById('mainContent');
        const isAdmin = AuthStore.hasRole('ROLE_ADMIN');

        const [depts, deptReport] = await Promise.all([
            Api.get('/api/departments'),
            Api.get('/api/reports/departments')
        ]);
        cachedDepartments = depts;
        const statsMap = {};
        (deptReport.rows || []).forEach(r => { statsMap[r.id] = r; });

        container.innerHTML = `
            <div class="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
                <div>
                    <h4 class="fw-bold mb-1">Hospital Departments</h4>
                    <div class="text-muted small">Clinical departments, heads of department, and workload statistics</div>
                </div>
                ${isAdmin ? `<button class="btn btn-primary" id="addDeptBtn"><i class="bi bi-plus-circle me-1"></i> Add Department</button>` : ''}
            </div>

            <div class="row g-3">
                ${depts.map(d => {
                    const st = statsMap[d.id] || {};
                    return `
                        <div class="col-md-6 col-xl-4">
                            <div class="card-saas p-3 h-100 d-flex flex-column">
                                <div class="d-flex justify-content-between align-items-start mb-2">
                                    <div>
                                        <span class="badge bg-primary bg-opacity-10 text-primary mb-1">${UI.escapeHtml(d.code)}</span>
                                        <h5 class="fw-bold mb-0">${UI.escapeHtml(d.name)}</h5>
                                    </div>
                                    ${UI.statusBadge(d.active ? 'ACTIVE' : 'INACTIVE')}
                                </div>
                                <p class="small text-muted flex-grow-1">${UI.escapeHtml(d.description || 'No description')}</p>
                                <div class="small mb-2">
                                    <div><strong>Head:</strong> ${UI.escapeHtml(d.headDoctorName || 'Unassigned')}</div>
                                    <div><strong>Location:</strong> ${UI.escapeHtml(d.location || 'Main Block')}</div>
                                </div>
                                <div class="row g-2 text-center bg-light rounded-3 p-2 mb-3 small">
                                    <div class="col-4"><div class="fw-bold">${d.doctorCount}</div><div class="text-muted" style="font-size:0.72rem;">Doctors</div></div>
                                    <div class="col-4"><div class="fw-bold text-primary">${st.totalAppointments ?? 0}</div><div class="text-muted" style="font-size:0.72rem;">Total Appts</div></div>
                                    <div class="col-4"><div class="fw-bold text-success">${st.completedAppointments ?? 0}</div><div class="text-muted" style="font-size:0.72rem;">Completed</div></div>
                                </div>
                                <div class="d-flex gap-2">
                                    <button class="btn btn-sm btn-outline-primary flex-grow-1" onclick="window.DoctorsDeptModule.viewDeptDoctors(${d.id}, '${UI.escapeHtml(d.name)}')">
                                        <i class="bi bi-people me-1"></i> View Doctors
                                    </button>
                                    ${isAdmin ? `
                                        <button class="btn btn-sm btn-outline-secondary" onclick="window.DoctorsDeptModule.openDeptModal(${d.id})"><i class="bi bi-pencil"></i></button>
                                        <button class="btn btn-sm btn-outline-${d.active ? 'warning' : 'success'}" onclick="window.DoctorsDeptModule.toggleDeptStatus(${d.id})"><i class="bi bi-power"></i></button>
                                    ` : ''}
                                </div>
                            </div>
                        </div>
                    `;
                }).join('')}
            </div>
        `;

        if (isAdmin) {
            document.getElementById('addDeptBtn').addEventListener('click', () => openDeptModal(null));
        }
    }

    async function viewDeptDoctors(deptId, deptName) {
        const docs = await Api.get(`/api/doctors/department/${deptId}`);
        const html = docs.length === 0
            ? `<p class="text-muted mb-0">No active doctors assigned to ${UI.escapeHtml(deptName)}.</p>`
            : `<ul class="list-group list-group-flush">
                ${docs.map(d => `<li class="list-group-item d-flex justify-content-between align-items-center">
                    <div>
                        <div class="fw-semibold">${UI.escapeHtml(d.fullName)}</div>
                        <div class="small text-muted">${UI.escapeHtml(d.qualification)} • ${d.experienceYears} yrs exp</div>
                    </div>
                    <span class="badge bg-primary rounded-pill">${UI.formatCurrency(d.consultationFee)}</span>
                </li>`).join('')}
            </ul>`;
        UI.openModal(`Doctors in ${deptName}`, html);
    }

    function openDeptModal(deptId) {
        const dept = deptId ? cachedDepartments.find(x => x.id === deptId) : null;
        const html = `
            <form id="deptForm">
                <div class="row g-3">
                    <div class="col-md-8">
                        <label class="form-label small fw-semibold">Department Name *</label>
                        <input type="text" class="form-control" id="deptName" value="${UI.escapeHtml(dept?.name || '')}" required>
                    </div>
                    <div class="col-md-4">
                        <label class="form-label small fw-semibold">Code *</label>
                        <input type="text" class="form-control" id="deptCode" value="${UI.escapeHtml(dept?.code || '')}" ${dept ? 'readonly' : ''} placeholder="CARD" required>
                    </div>
                    <div class="col-md-6">
                        <label class="form-label small fw-semibold">Head Doctor Name</label>
                        <input type="text" class="form-control" id="deptHead" value="${UI.escapeHtml(dept?.headDoctorName || '')}">
                    </div>
                    <div class="col-md-6">
                        <label class="form-label small fw-semibold">Location</label>
                        <input type="text" class="form-control" id="deptLocation" value="${UI.escapeHtml(dept?.location || '')}" placeholder="Block A, 2nd Floor">
                    </div>
                    <div class="col-12">
                        <label class="form-label small fw-semibold">Description</label>
                        <textarea class="form-control" id="deptDesc" rows="3">${UI.escapeHtml(dept?.description || '')}</textarea>
                    </div>
                </div>
                <div class="mt-4 d-flex justify-content-end gap-2">
                    <button type="button" class="btn btn-light" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn btn-primary">${dept ? 'Update' : 'Create'} Department</button>
                </div>
            </form>
        `;
        UI.openModal(dept ? 'Edit Department' : 'New Department', html);

        document.getElementById('deptForm').addEventListener('submit', async (e) => {
            e.preventDefault();
            const payload = {
                name: document.getElementById('deptName').value.trim(),
                code: document.getElementById('deptCode').value.trim().toUpperCase(),
                headDoctorName: document.getElementById('deptHead').value.trim(),
                location: document.getElementById('deptLocation').value.trim(),
                description: document.getElementById('deptDesc').value.trim(),
                active: dept ? dept.active : true
            };
            try {
                if (dept) {
                    await Api.put(`/api/departments/${dept.id}`, payload);
                    UI.toast('Department updated');
                } else {
                    await Api.post('/api/departments', payload);
                    UI.toast('Department created');
                }
                UI.closeModal();
                renderDepartments();
            } catch (err) {
                UI.toast(err.message, 'danger');
            }
        });
    }

    async function toggleDeptStatus(id) {
        try {
            await Api.put(`/api/departments/${id}/toggle-status`);
            UI.toast('Department status updated');
            renderDepartments();
        } catch (err) {
            UI.toast(err.message, 'danger');
        }
    }

    return {
        renderDoctors, openDoctorModal, toggleDoctorStatus, viewDoctorHistory, openAvailabilityModal, deleteAvailability,
        renderDepartments, viewDeptDoctors, openDeptModal, toggleDeptStatus
    };
})();
