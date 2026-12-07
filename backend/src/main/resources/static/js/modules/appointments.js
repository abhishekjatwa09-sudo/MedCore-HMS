// Appointments Management Module
window.AppointmentsModule = (() => {
    let allPatients = [];
    let allDoctors = [];
    let allDepts = [];

    async function render() {
        const container = document.getElementById('mainContent');
        const [appts, patients, doctors, depts] = await Promise.all([
            Api.get('/api/appointments'),
            Api.get('/api/patients'),
            Api.get('/api/doctors'),
            Api.get('/api/departments')
        ]);

        allPatients = patients;
        allDoctors = doctors;
        allDepts = depts;

        container.innerHTML = `
            <div class="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
                <div>
                    <h4 class="fw-bold mb-1">Appointments</h4>
                    <div class="text-muted small">Schedule consultations, check slot availability, and prevent booking conflicts</div>
                </div>
                <button class="btn btn-primary" id="bookApptBtn">
                    <i class="bi bi-calendar-plus me-1"></i> Book Appointment
                </button>
            </div>

            <!-- Filters -->
            <div class="card-saas p-3 mb-3">
                <div class="row g-2 align-items-end">
                    <div class="col-md-3">
                        <label class="form-label small fw-semibold mb-1">Department</label>
                        <select class="form-select form-select-sm" id="filterApptDept">
                            <option value="">All Departments</option>
                            ${depts.map(d => `<option value="${d.id}">${UI.escapeHtml(d.name)}</option>`).join('')}
                        </select>
                    </div>
                    <div class="col-md-3">
                        <label class="form-label small fw-semibold mb-1">Doctor</label>
                        <select class="form-select form-select-sm" id="filterApptDoc">
                            <option value="">All Doctors</option>
                            ${doctors.map(d => `<option value="${d.id}">${UI.escapeHtml(d.fullName)}</option>`).join('')}
                        </select>
                    </div>
                    <div class="col-md-2">
                        <label class="form-label small fw-semibold mb-1">Status</label>
                        <select class="form-select form-select-sm" id="filterApptStatus">
                            <option value="">All Statuses</option>
                            <option value="PENDING">PENDING</option>
                            <option value="CONFIRMED">CONFIRMED</option>
                            <option value="COMPLETED">COMPLETED</option>
                            <option value="CANCELLED">CANCELLED</option>
                        </select>
                    </div>
                    <div class="col-md-2">
                        <label class="form-label small fw-semibold mb-1">Date</label>
                        <input type="date" class="form-control form-control-sm" id="filterApptDate">
                    </div>
                    <div class="col-md-2 d-flex gap-1">
                        <button class="btn btn-sm btn-primary flex-grow-1" id="applyApptFilterBtn">Filter</button>
                        <button class="btn btn-sm btn-outline-secondary" id="resetApptFilterBtn">Reset</button>
                    </div>
                </div>
            </div>

            <div class="card-saas p-3">
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead>
                            <tr>
                                <th>Appt No</th>
                                <th>Patient</th>
                                <th>Doctor &amp; Dept</th>
                                <th>Date &amp; Time</th>
                                <th>Status</th>
                                <th>Reason</th>
                                <th class="text-end">Actions</th>
                            </tr>
                        </thead>
                        <tbody id="appointmentsTableBody"></tbody>
                    </table>
                </div>
            </div>
        `;

        renderRows(appts);

        document.getElementById('bookApptBtn').addEventListener('click', openBookModal);
        document.getElementById('applyApptFilterBtn').addEventListener('click', applyFilters);
        document.getElementById('resetApptFilterBtn').addEventListener('click', () => {
            document.getElementById('filterApptDept').value = '';
            document.getElementById('filterApptDoc').value = '';
            document.getElementById('filterApptStatus').value = '';
            document.getElementById('filterApptDate').value = '';
            applyFilters();
        });
    }

    async function applyFilters() {
        const params = new URLSearchParams();
        const dept = document.getElementById('filterApptDept').value;
        const doc = document.getElementById('filterApptDoc').value;
        const status = document.getElementById('filterApptStatus').value;
        const date = document.getElementById('filterApptDate').value;
        if (dept) params.append('departmentId', dept);
        if (doc) params.append('doctorId', doc);
        if (status) params.append('status', status);
        if (date) params.append('date', date);

        const filtered = await Api.get(`/api/appointments/filter?${params.toString()}`);
        renderRows(filtered);
    }

    function renderRows(list) {
        const tbody = document.getElementById('appointmentsTableBody');
        if (!list || !list.length) {
            tbody.innerHTML = `<tr><td colspan="7" class="text-center py-4 text-muted">No appointments found.</td></tr>`;
            return;
        }
        const canClinical = AuthStore.hasRole('ROLE_ADMIN', 'ROLE_DOCTOR');
        const canBilling = AuthStore.hasRole('ROLE_ADMIN', 'ROLE_RECEPTIONIST');

        tbody.innerHTML = list.map(a => `
            <tr>
                <td><span class="fw-semibold text-primary">${UI.escapeHtml(a.appointmentNumber)}</span></td>
                <td>
                    <a href="javascript:void(0)" class="fw-semibold text-decoration-none" onclick="window.PatientsModule.openProfile(${a.patientId})">${UI.escapeHtml(a.patientName)}</a>
                    <div class="small text-muted">${UI.escapeHtml(a.patientRegNo)} • ${UI.escapeHtml(a.patientPhone)}</div>
                </td>
                <td>
                    <div class="fw-semibold">${UI.escapeHtml(a.doctorName)}</div>
                    <div class="small text-muted">${UI.escapeHtml(a.departmentName)}</div>
                </td>
                <td>
                    <div class="fw-semibold">${a.appointmentDate}</div>
                    <div class="small text-muted"><i class="bi bi-clock me-1"></i>${a.appointmentTime}</div>
                </td>
                <td>${UI.statusBadge(a.status)}</td>
                <td class="small" style="max-width: 200px;">${UI.escapeHtml(a.reason || '—')}</td>
                <td class="text-end text-nowrap">
                    ${a.status === 'PENDING' ? `<button class="btn btn-sm btn-outline-info me-1" onclick="window.AppointmentsModule.updateStatus(${a.id}, 'CONFIRMED')" title="Confirm"><i class="bi bi-check2"></i></button>` : ''}
                    ${a.status === 'CONFIRMED' || a.status === 'PENDING' ? `
                        <button class="btn btn-sm btn-outline-success me-1" onclick="window.AppointmentsModule.updateStatus(${a.id}, 'COMPLETED')" title="Mark Completed"><i class="bi bi-check2-all"></i></button>
                        <button class="btn btn-sm btn-outline-secondary me-1" onclick="window.AppointmentsModule.openReschedule(${a.id}, ${a.doctorId}, '${a.appointmentDate}')" title="Reschedule"><i class="bi bi-calendar-event"></i></button>
                        <button class="btn btn-sm btn-outline-danger me-1" onclick="window.AppointmentsModule.updateStatus(${a.id}, 'CANCELLED')" title="Cancel"><i class="bi bi-x-lg"></i></button>
                    ` : ''}
                    ${canClinical && a.status !== 'CANCELLED' ? `
                        <button class="btn btn-sm btn-outline-primary me-1" onclick="window.ClinicalModule.openCreateRecordForAppt(${a.id}, ${a.patientId}, ${a.doctorId})" title="Add Medical Record"><i class="bi bi-file-medical"></i></button>
                        <button class="btn btn-sm btn-outline-dark me-1" onclick="window.ClinicalModule.openCreateRxForAppt(${a.id}, ${a.patientId}, ${a.doctorId})" title="Write Prescription"><i class="bi bi-capsule"></i></button>
                    ` : ''}
                    ${canBilling && a.status !== 'CANCELLED' ? `
                        <button class="btn btn-sm btn-outline-success" onclick="window.BillingModule.openCreateBillForAppt(${a.id}, ${a.patientId})" title="Generate Bill"><i class="bi bi-receipt"></i></button>
                    ` : ''}
                </td>
            </tr>
        `).join('');
    }

    async function updateStatus(id, status) {
        const doUpdate = async () => {
            try {
                await Api.put(`/api/appointments/${id}/status?status=${status}`);
                UI.toast(`Appointment marked as ${status}`);
                applyFilters();
            } catch (err) {
                UI.toast(err.message, 'danger');
            }
        };
        if (status === 'CANCELLED') {
            UI.confirm('Cancel Appointment', 'Are you sure you want to cancel this appointment?', doUpdate);
        } else {
            await doUpdate();
        }
    }

    function openBookModal() {
        const today = new Date().toISOString().split('T')[0];
        const activeDepts = allDepts.filter(d => d.active);
        const activeDocs = allDoctors.filter(d => d.active);

        const html = `
            <form id="bookApptForm">
                <div class="row g-3">
                    <div class="col-md-6">
                        <label class="form-label small fw-semibold">Patient *</label>
                        <select class="form-select" id="bookPatientId" required>
                            <option value="">-- Select Patient --</option>
                            ${allPatients.map(p => `<option value="${p.id}">${UI.escapeHtml(p.fullName)} (${UI.escapeHtml(p.patientRegNo)})</option>`).join('')}
                        </select>
                    </div>
                    <div class="col-md-6">
                        <label class="form-label small fw-semibold">Department *</label>
                        <select class="form-select" id="bookDeptId" required>
                            <option value="">-- Select Department --</option>
                            ${activeDepts.map(d => `<option value="${d.id}">${UI.escapeHtml(d.name)}</option>`).join('')}
                        </select>
                    </div>
                    <div class="col-md-6">
                        <label class="form-label small fw-semibold">Doctor *</label>
                        <select class="form-select" id="bookDoctorId" required>
                            <option value="">-- Select Doctor --</option>
                            ${activeDocs.map(d => `<option value="${d.id}" data-dept="${d.departmentId}">${UI.escapeHtml(d.fullName)} (${UI.escapeHtml(d.departmentName)})</option>`).join('')}
                        </select>
                    </div>
                    <div class="col-md-6">
                        <label class="form-label small fw-semibold">Appointment Date *</label>
                        <input type="date" class="form-control" id="bookDate" min="${today}" value="${today}" required>
                    </div>

                    <div class="col-12">
                        <div class="d-flex justify-content-between align-items-center mb-2">
                            <label class="form-label small fw-semibold mb-0">Available Time Slots *</label>
                            <button type="button" class="btn btn-sm btn-outline-primary" id="aiSuggestSlotsBtn">
                                <i class="bi bi-stars me-1"></i> AI Smart Slot Assistant
                            </button>
                        </div>
                        <div id="aiSlotAdvice" class="alert alert-info py-2 px-3 small d-none mb-2"></div>
                        <div id="slotContainer" class="d-flex flex-wrap gap-2 p-2 bg-light rounded border">
                            <span class="text-muted small">Select a doctor and date to view available slots.</span>
                        </div>
                        <input type="hidden" id="selectedSlotTime" required>
                    </div>

                    <div class="col-12">
                        <label class="form-label small fw-semibold">Reason / Symptoms</label>
                        <textarea class="form-control" id="bookReason" rows="2" placeholder="Describe reason for visit..."></textarea>
                    </div>
                </div>
                <div class="mt-4 d-flex justify-content-end gap-2">
                    <button type="button" class="btn btn-light" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn btn-primary px-4">Confirm Booking</button>
                </div>
            </form>
        `;

        UI.openModal('Book New Appointment', html);

        const deptSel = document.getElementById('bookDeptId');
        const docSel = document.getElementById('bookDoctorId');
        const dateInp = document.getElementById('bookDate');

        deptSel.addEventListener('change', () => {
            const deptId = deptSel.value;
            const filteredDocs = deptId ? activeDocs.filter(d => String(d.departmentId) === deptId) : activeDocs;
            docSel.innerHTML = `<option value="">-- Select Doctor --</option>` +
                filteredDocs.map(d => `<option value="${d.id}" data-dept="${d.departmentId}">${UI.escapeHtml(d.fullName)} (${UI.escapeHtml(d.departmentName)})</option>`).join('');
            document.getElementById('slotContainer').innerHTML = `<span class="text-muted small">Select a doctor to load slots.</span>`;
        });

        const loadSlots = async () => {
            const docId = docSel.value;
            const dVal = dateInp.value;
            document.getElementById('selectedSlotTime').value = '';
            if (!docId || !dVal) return;

            // Sync department if doctor picked first
            const chosenDoc = activeDocs.find(x => String(x.id) === docId);
            if (chosenDoc && !deptSel.value) {
                deptSel.value = chosenDoc.departmentId;
            }

            const slots = await Api.get(`/api/appointments/slots?doctorId=${docId}&date=${dVal}`, { loader: false });
            const box = document.getElementById('slotContainer');
            if (!slots.length) {
                box.innerHTML = `<span class="text-danger small">No schedule slots available on this day.</span>`;
                return;
            }
            box.innerHTML = slots.map(s => `
                <button type="button" class="slot-btn" data-time="${s.formattedTime}" ${s.available ? '' : 'disabled'}>
                    ${s.formattedTime} ${s.available ? '' : '(Booked)'}
                </button>
            `).join('');

            box.querySelectorAll('.slot-btn:not(:disabled)').forEach(btn => {
                btn.addEventListener('click', () => {
                    box.querySelectorAll('.slot-btn').forEach(b => b.classList.remove('selected'));
                    btn.classList.add('selected');
                    document.getElementById('selectedSlotTime').value = btn.dataset.time;
                });
            });
        };

        docSel.addEventListener('change', loadSlots);
        dateInp.addEventListener('change', loadSlots);

        document.getElementById('aiSuggestSlotsBtn').addEventListener('click', async () => {
            const docId = docSel.value;
            const dVal = dateInp.value;
            if (!docId) {
                UI.toast('Please select a doctor first', 'warning');
                return;
            }
            try {
                const suggestion = await Api.get(`/api/ai/suggest-slots?doctorId=${docId}&date=${dVal}`);
                const adviceBox = document.getElementById('aiSlotAdvice');
                adviceBox.classList.remove('d-none');
                adviceBox.innerHTML = `<i class="bi bi-stars me-1"></i><strong>AI Slot Assistant (${UI.escapeHtml(suggestion.engineSource)}):</strong> ${UI.escapeHtml(suggestion.reasoning)}`;
                if (suggestion.suggestedDate && suggestion.suggestedDate !== dVal) {
                    dateInp.value = suggestion.suggestedDate;
                }
                await loadSlots();
                if (suggestion.recommendedSlots && suggestion.recommendedSlots.length > 0) {
                    const bestTime = suggestion.recommendedSlots[0].formattedTime;
                    const bestBtn = document.querySelector(`.slot-btn[data-time="${bestTime}"]`);
                    if (bestBtn && !bestBtn.disabled) bestBtn.click();
                }
            } catch (err) {
                UI.toast(err.message, 'danger');
            }
        });

        document.getElementById('bookApptForm').addEventListener('submit', async (e) => {
            e.preventDefault();
            const slotTime = document.getElementById('selectedSlotTime').value;
            if (!slotTime) {
                UI.toast('Please select an available time slot', 'warning');
                return;
            }
            const formattedTime = slotTime.length === 5 ? `${slotTime}:00` : slotTime;
            try {
                await Api.post('/api/appointments', {
                    patientId: Number(document.getElementById('bookPatientId').value),
                    doctorId: Number(docSel.value),
                    departmentId: Number(deptSel.value),
                    appointmentDate: dateInp.value,
                    appointmentTime: formattedTime,
                    reason: document.getElementById('bookReason').value.trim(),
                    status: 'CONFIRMED'
                });
                UI.toast('Appointment booked successfully!');
                UI.closeModal();
                render();
            } catch (err) {
                UI.toast(err.message, 'danger');
            }
        });
    }

    function openReschedule(apptId, doctorId, currentDate) {
        const today = new Date().toISOString().split('T')[0];
        const html = `
            <form id="rescheduleForm">
                <div class="mb-3">
                    <label class="form-label small fw-semibold">New Date *</label>
                    <input type="date" class="form-control" id="reschedDate" min="${today}" value="${currentDate >= today ? currentDate : today}" required>
                </div>
                <div class="mb-3">
                    <label class="form-label small fw-semibold">Select Available Time Slot *</label>
                    <div id="reschedSlots" class="d-flex flex-wrap gap-2 p-2 bg-light rounded border">Loading slots...</div>
                    <input type="hidden" id="reschedTime" required>
                </div>
                <div class="d-flex justify-content-end gap-2">
                    <button type="button" class="btn btn-light" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn btn-primary">Reschedule Appointment</button>
                </div>
            </form>
        `;
        UI.openModal('Reschedule Appointment', html);

        const loadSlots = async () => {
            const dVal = document.getElementById('reschedDate').value;
            const slots = await Api.get(`/api/appointments/slots?doctorId=${doctorId}&date=${dVal}`, { loader: false });
            const box = document.getElementById('reschedSlots');
            box.innerHTML = slots.map(s => `
                <button type="button" class="slot-btn" data-time="${s.formattedTime}" ${s.available ? '' : 'disabled'}>${s.formattedTime}</button>
            `).join('');
            box.querySelectorAll('.slot-btn:not(:disabled)').forEach(btn => {
                btn.addEventListener('click', () => {
                    box.querySelectorAll('.slot-btn').forEach(b => b.classList.remove('selected'));
                    btn.classList.add('selected');
                    document.getElementById('reschedTime').value = btn.dataset.time;
                });
            });
        };

        document.getElementById('reschedDate').addEventListener('change', loadSlots);
        loadSlots();

        document.getElementById('rescheduleForm').addEventListener('submit', async (e) => {
            e.preventDefault();
            const t = document.getElementById('reschedTime').value;
            if (!t) { UI.toast('Please pick a time slot', 'warning'); return; }
            const formatted = t.length === 5 ? `${t}:00` : t;
            try {
                await Api.put(`/api/appointments/${apptId}/reschedule?date=${document.getElementById('reschedDate').value}&time=${formatted}`);
                UI.toast('Appointment rescheduled');
                UI.closeModal();
                applyFilters();
            } catch (err) {
                UI.toast(err.message, 'danger');
            }
        });
    }

    return { render, updateStatus, openReschedule };
})();
