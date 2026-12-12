// Patients, Add/Edit Patient, and Patient Profile Module
window.PatientsModule = (() => {
    let cachedPatients = [];

    async function renderList() {
        const container = document.getElementById('mainContent');
        container.innerHTML = `
            <div class="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
                <div>
                    <h4 class="fw-bold mb-1">Patients Directory</h4>
                    <div class="text-muted small">Manage registered patients, medical histories, and clinical profiles</div>
                </div>
                <button class="btn btn-primary" onclick="window.App.navigate('add-patient')">
                    <i class="bi bi-person-plus-fill me-1"></i> Register New Patient
                </button>
            </div>

            <div class="card-saas p-3">
                <div class="row g-2 mb-3">
                    <div class="col-md-6">
                        <div class="input-group">
                            <span class="input-group-text bg-light"><i class="bi bi-search"></i></span>
                            <input type="text" class="form-control" id="patientSearchInput" placeholder="Search by name, registration no, phone, or email...">
                            <button class="btn btn-outline-secondary" id="clearPatientSearchBtn">Clear</button>
                        </div>
                    </div>
                </div>

                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead>
                            <tr>
                                <th>Reg No</th>
                                <th>Patient Name</th>
                                <th>Age / Gender</th>
                                <th>Blood Group</th>
                                <th>Phone</th>
                                <th>Allergies</th>
                                <th class="text-end">Actions</th>
                            </tr>
                        </thead>
                        <tbody id="patientsTableBody">
                            <tr><td colspan="7" class="text-center py-4 text-muted">Loading patients...</td></tr>
                        </tbody>
                    </table>
                </div>
            </div>
        `;

        await loadPatients();

        const searchInput = document.getElementById('patientSearchInput');
        let timer;
        searchInput.addEventListener('input', () => {
            clearTimeout(timer);
            timer = setTimeout(async () => {
                const q = searchInput.value.trim();
                if (q) {
                    const filtered = await Api.get(`/api/patients/search?query=${encodeURIComponent(q)}`, { loader: false });
                    renderRows(filtered);
                } else {
                    renderRows(cachedPatients);
                }
            }, 250);
        });

        document.getElementById('clearPatientSearchBtn').addEventListener('click', () => {
            searchInput.value = '';
            renderRows(cachedPatients);
        });
    }

    async function loadPatients() {
        cachedPatients = await Api.get('/api/patients');
        renderRows(cachedPatients);
    }

    function renderRows(list) {
        const tbody = document.getElementById('patientsTableBody');
        if (!list || list.length === 0) {
            tbody.innerHTML = `<tr><td colspan="7" class="text-center py-4 text-muted">No patients found matching criteria.</td></tr>`;
            return;
        }
        const isAdmin = AuthStore.hasRole('ROLE_ADMIN');
        tbody.innerHTML = list.map(p => `
            <tr>
                <td><span class="fw-semibold text-primary">${UI.escapeHtml(p.patientRegNo)}</span></td>
                <td>
                    <div class="fw-semibold">${UI.escapeHtml(p.fullName)}</div>
                    <div class="small text-muted">${UI.escapeHtml(p.email || 'No email')}</div>
                </td>
                <td>${p.age} yrs / <span class="badge bg-light text-dark border">${UI.escapeHtml(p.gender)}</span></td>
                <td><span class="badge bg-danger bg-opacity-10 text-danger fw-bold">${UI.escapeHtml(p.bloodGroup || 'N/A')}</span></td>
                <td>${UI.escapeHtml(p.phone)}</td>
                <td>
                    ${p.allergies && p.allergies.toLowerCase() !== 'none known'
                        ? `<span class="badge bg-warning text-dark"><i class="bi bi-exclamation-triangle me-1"></i>${UI.escapeHtml(p.allergies)}</span>`
                        : `<span class="text-muted small">${UI.escapeHtml(p.allergies || 'None')}</span>`}
                </td>
                <td class="text-end">
                    <button class="btn btn-sm btn-outline-primary me-1" onclick="window.PatientsModule.openProfile(${p.id})" title="View Profile">
                        <i class="bi bi-eye"></i> Profile
                    </button>
                    <button class="btn btn-sm btn-outline-secondary me-1" onclick="window.PatientsModule.openEdit(${p.id})" title="Edit Patient">
                        <i class="bi bi-pencil"></i>
                    </button>
                    ${isAdmin ? `<button class="btn btn-sm btn-outline-danger" onclick="window.PatientsModule.deletePatient(${p.id}, '${UI.escapeHtml(p.fullName)}')" title="Delete"><i class="bi bi-trash"></i></button>` : ''}
                </td>
            </tr>
        `).join('');
    }

    async function renderForm(patientId = null) {
        const container = document.getElementById('mainContent');
        let patient = null;
        if (patientId) {
            patient = await Api.get(`/api/patients/${patientId}`);
        }

        container.innerHTML = `
            <div class="d-flex justify-content-between align-items-center mb-3">
                <div>
                    <h4 class="fw-bold mb-1">${patient ? 'Edit Patient Record' : 'Register New Patient'}</h4>
                    <div class="text-muted small">${patient ? 'Updating ' + UI.escapeHtml(patient.patientRegNo) : 'Enter patient demographic, contact, and medical baseline details'}</div>
                </div>
                <button class="btn btn-outline-secondary btn-sm" onclick="window.App.navigate('patients')">
                    <i class="bi bi-arrow-left me-1"></i> Back to Patients
                </button>
            </div>

            <form id="patientForm" class="card-saas p-4" novalidate>
                <div class="alert alert-danger d-none py-2 small" id="patientFormAlert"></div>
                <div class="row g-3">
                    <div class="col-md-6">
                        <label class="form-label small fw-semibold">Full Name *</label>
                        <input type="text" class="form-control" id="patFullName" value="${UI.escapeHtml(patient?.fullName || '')}" required>
                        <div class="invalid-feedback">Patient full name is required.</div>
                    </div>
                    <div class="col-md-3">
                        <label class="form-label small fw-semibold">Date of Birth *</label>
                        <input type="date" class="form-control" id="patDob" value="${patient?.dateOfBirth || ''}" max="${new Date().toISOString().split('T')[0]}" required>
                        <div class="invalid-feedback">Date of birth is required.</div>
                    </div>
                    <div class="col-md-3">
                        <label class="form-label small fw-semibold">Calculated Age</label>
                        <input type="text" class="form-control bg-light" id="patAgePreview" value="${patient ? patient.age + ' years' : 'Auto-calculated'}" readonly>
                    </div>

                    <div class="col-md-3">
                        <label class="form-label small fw-semibold">Gender *</label>
                        <select class="form-select" id="patGender" required>
                            <option value="MALE" ${patient?.gender === 'MALE' ? 'selected' : ''}>Male</option>
                            <option value="FEMALE" ${patient?.gender === 'FEMALE' ? 'selected' : ''}>Female</option>
                            <option value="OTHER" ${patient?.gender === 'OTHER' ? 'selected' : ''}>Other</option>
                        </select>
                    </div>
                    <div class="col-md-3">
                        <label class="form-label small fw-semibold">Blood Group</label>
                        <select class="form-select" id="patBloodGroup">
                            <option value="">Select</option>
                            ${['A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-'].map(bg =>
                                `<option value="${bg}" ${patient?.bloodGroup === bg ? 'selected' : ''}>${bg}</option>`
                            ).join('')}
                        </select>
                    </div>
                    <div class="col-md-3">
                        <label class="form-label small fw-semibold">Mobile Number *</label>
                        <input type="tel" inputmode="numeric" class="form-control" id="patPhone" placeholder="10-digit mobile (0-9)" value="${UI.escapeHtml(patient?.phone || '')}" required>
                        <div class="invalid-feedback" id="patPhoneError">Mobile number must contain exactly 10 digits.</div>
                    </div>
                    <div class="col-md-3">
                        <label class="form-label small fw-semibold">Email Address</label>
                        <input type="email" class="form-control" id="patEmail" value="${UI.escapeHtml(patient?.email || '')}">
                    </div>

                    <div class="col-md-6">
                        <label class="form-label small fw-semibold">Residential Address</label>
                        <input type="text" class="form-control" id="patAddress" value="${UI.escapeHtml(patient?.address || '')}">
                    </div>
                    <div class="col-md-3">
                        <label class="form-label small fw-semibold">Emergency Contact Name</label>
                        <input type="text" class="form-control" id="patEmergName" value="${UI.escapeHtml(patient?.emergencyContactName || '')}">
                    </div>
                    <div class="col-md-3">
                        <label class="form-label small fw-semibold">Emergency Contact Phone</label>
                        <input type="text" class="form-control" id="patEmergPhone" value="${UI.escapeHtml(patient?.emergencyContactPhone || '')}">
                    </div>

                    <div class="col-md-6">
                        <label class="form-label small fw-semibold">Known Allergies</label>
                        <textarea class="form-control" id="patAllergies" rows="3" placeholder="e.g., Penicillin, Sulfa drugs, None known">${UI.escapeHtml(patient?.allergies || '')}</textarea>
                    </div>
                    <div class="col-md-6">
                        <label class="form-label small fw-semibold">Medical History / Baseline Conditions</label>
                        <textarea class="form-control" id="patHistory" rows="3" placeholder="e.g., Hypertension, Type 2 Diabetes, Prior surgeries">${UI.escapeHtml(patient?.medicalHistory || '')}</textarea>
                    </div>
                </div>

                <div class="mt-4 d-flex gap-2 justify-content-end">
                    <button type="button" class="btn btn-light" onclick="window.App.navigate('patients')">Cancel</button>
                    <button type="submit" class="btn btn-primary px-4">
                        <i class="bi bi-check-lg me-1"></i> ${patient ? 'Update Patient' : 'Save Patient'}
                    </button>
                </div>
            </form>
        `;

        document.getElementById('patDob').addEventListener('change', (e) => {
            const dob = new Date(e.target.value);
            if (!isNaN(dob)) {
                const diff = Date.now() - dob.getTime();
                const age = Math.floor(diff / (365.25 * 24 * 60 * 60 * 1000));
                document.getElementById('patAgePreview').value = age >= 0 ? `${age} years` : 'Invalid';
            }
        });

        const phoneRegex = /^[0-9]{10}$/;
        const phoneInput = document.getElementById('patPhone');
        const phoneErrorEl = document.getElementById('patPhoneError');
        const fullNameInput = document.getElementById('patFullName');
        const dobInput = document.getElementById('patDob');
        const formAlert = document.getElementById('patientFormAlert');

        const validatePhoneField = () => {
            const val = phoneInput.value.trim();
            if (!phoneRegex.test(val)) {
                phoneInput.classList.add('is-invalid');
                phoneErrorEl.textContent = 'Mobile number must contain exactly 10 digits.';
                return false;
            }
            phoneInput.classList.remove('is-invalid');
            return true;
        };

        phoneInput.addEventListener('input', () => {
            if (phoneInput.classList.contains('is-invalid') || phoneInput.value.trim().length > 0) {
                validatePhoneField();
            }
            formAlert.classList.add('d-none');
        });

        document.getElementById('patientForm').addEventListener('submit', async (e) => {
            e.preventDefault();
            formAlert.classList.add('d-none');

            let valid = true;
            if (!fullNameInput.value.trim()) {
                fullNameInput.classList.add('is-invalid');
                valid = false;
            } else {
                fullNameInput.classList.remove('is-invalid');
            }
            if (!dobInput.value) {
                dobInput.classList.add('is-invalid');
                valid = false;
            } else {
                dobInput.classList.remove('is-invalid');
            }
            if (!validatePhoneField()) {
                valid = false;
            }
            if (!valid) {
                if (phoneInput.classList.contains('is-invalid')) {
                    formAlert.textContent = 'Mobile number must contain exactly 10 digits.';
                    formAlert.classList.remove('d-none');
                    phoneInput.focus();
                }
                return;
            }

            const payload = {
                patientRegNo: patient?.patientRegNo || null,
                fullName: fullNameInput.value.trim(),
                dateOfBirth: dobInput.value,
                gender: document.getElementById('patGender').value,
                bloodGroup: document.getElementById('patBloodGroup').value,
                phone: phoneInput.value.trim(),
                email: document.getElementById('patEmail').value.trim(),
                address: document.getElementById('patAddress').value.trim(),
                emergencyContactName: document.getElementById('patEmergName').value.trim(),
                emergencyContactPhone: document.getElementById('patEmergPhone').value.trim(),
                allergies: document.getElementById('patAllergies').value.trim(),
                medicalHistory: document.getElementById('patHistory').value.trim()
            };

            try {
                let saved;
                if (patient) {
                    saved = await Api.put(`/api/patients/${patient.id}`, payload);
                    UI.toast('Patient updated successfully');
                } else {
                    saved = await Api.post('/api/patients', payload);
                    UI.toast('Patient registered successfully');
                }
                openProfile(saved.id);
            } catch (err) {
                const msg = (err.fieldErrors && err.fieldErrors.phone) ? err.fieldErrors.phone : err.message;
                if (msg.toLowerCase().includes('mobile number')) {
                    phoneInput.classList.add('is-invalid');
                    phoneErrorEl.textContent = msg;
                    phoneInput.focus();
                }
                formAlert.textContent = msg;
                formAlert.classList.remove('d-none');
                UI.toast(msg, 'danger');
            }
        });
    }

    async function openProfile(patientId) {
        window.App.setPageTitle('Patient Profile');
        const container = document.getElementById('mainContent');
        const [profile, aiSummaries] = await Promise.all([
            Api.get(`/api/patients/${patientId}/profile`),
            Api.get(`/api/ai/summaries/patient/${patientId}`)
        ]);
        const p = profile.patient;
        const canClinical = AuthStore.hasRole('ROLE_ADMIN', 'ROLE_DOCTOR');

        container.innerHTML = `
            <div class="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
                <div class="d-flex align-items-center gap-3">
                    <button class="btn btn-light btn-sm border" onclick="window.App.navigate('patients')"><i class="bi bi-arrow-left"></i></button>
                    <div>
                        <h4 class="fw-bold mb-0">${UI.escapeHtml(p.fullName)} <span class="badge bg-primary bg-opacity-10 text-primary fs-6">${UI.escapeHtml(p.patientRegNo)}</span></h4>
                        <div class="text-muted small">${p.age} yrs • ${UI.escapeHtml(p.gender)} • Blood Group: <strong>${UI.escapeHtml(p.bloodGroup || 'N/A')}</strong> • Phone: ${UI.escapeHtml(p.phone)}</div>
                    </div>
                </div>
                <div class="d-flex gap-2">
                    ${canClinical ? `<button class="btn btn-outline-primary btn-sm" id="genHistoryAiBtn"><i class="bi bi-stars me-1"></i> AI Patient History Digest</button>` : ''}
                    <button class="btn btn-primary btn-sm" onclick="window.PatientsModule.openEdit(${p.id})"><i class="bi bi-pencil me-1"></i> Edit Patient</button>
                </div>
            </div>

            <!-- Alert Banner for Allergies & Medical History -->
            <div class="row g-3 mb-3">
                <div class="col-md-6">
                    <div class="card-saas p-3 border-start border-4 border-warning h-100">
                        <div class="small fw-bold text-warning text-uppercase mb-1"><i class="bi bi-exclamation-triangle me-1"></i>Recorded Allergies</div>
                        <div class="small">${UI.escapeHtml(p.allergies || 'None recorded')}</div>
                    </div>
                </div>
                <div class="col-md-6">
                    <div class="card-saas p-3 border-start border-4 border-info h-100">
                        <div class="small fw-bold text-info text-uppercase mb-1"><i class="bi bi-clipboard2-pulse me-1"></i>Medical History</div>
                        <div class="small">${UI.escapeHtml(p.medicalHistory || 'None recorded')}</div>
                    </div>
                </div>
            </div>

            <!-- Profile Metrics -->
            <div class="row g-3 mb-4">
                <div class="col-6 col-md-2"><div class="stat-card text-center"><div class="small text-muted">Appointments</div><h4 class="fw-bold mb-0">${profile.totalAppointments}</h4></div></div>
                <div class="col-6 col-md-2"><div class="stat-card text-center"><div class="small text-muted">Records</div><h4 class="fw-bold mb-0">${profile.totalMedicalRecords}</h4></div></div>
                <div class="col-6 col-md-2"><div class="stat-card text-center"><div class="small text-muted">Prescriptions</div><h4 class="fw-bold mb-0">${profile.totalPrescriptions}</h4></div></div>
                <div class="col-6 col-md-2"><div class="stat-card text-center"><div class="small text-muted">Total Billed</div><h6 class="fw-bold mb-0 mt-1">${UI.formatCurrency(profile.totalBilled)}</h6></div></div>
                <div class="col-6 col-md-2"><div class="stat-card text-center"><div class="small text-muted">Total Paid</div><h6 class="fw-bold mb-0 mt-1 text-success">${UI.formatCurrency(profile.totalPaid)}</h6></div></div>
                <div class="col-6 col-md-2"><div class="stat-card text-center"><div class="small text-muted">Balance Due</div><h6 class="fw-bold mb-0 mt-1 text-danger">${UI.formatCurrency(profile.outstandingBalance)}</h6></div></div>
            </div>

            <!-- AI Summaries Section -->
            <div id="patientAiBox" class="mb-4 ${aiSummaries.length === 0 ? 'd-none' : ''}">
                ${renderAiSummariesCards(aiSummaries, canClinical)}
            </div>

            <!-- History Tabs -->
            <div class="card-saas p-3">
                <ul class="nav nav-tabs mb-3" role="tablist">
                    <li class="nav-item"><button class="nav-link active" data-bs-toggle="tab" data-bs-target="#tabAppts">Appointments (${profile.appointments.length})</button></li>
                    <li class="nav-item"><button class="nav-link" data-bs-toggle="tab" data-bs-target="#tabRecords">Medical Records (${profile.medicalRecords.length})</button></li>
                    <li class="nav-item"><button class="nav-link" data-bs-toggle="tab" data-bs-target="#tabRx">Prescriptions (${profile.prescriptions.length})</button></li>
                    <li class="nav-item"><button class="nav-link" data-bs-toggle="tab" data-bs-target="#tabBills">Billing History (${profile.bills.length})</button></li>
                    <li class="nav-item"><button class="nav-link" data-bs-toggle="tab" data-bs-target="#tabDetails">Contact &amp; Emergency</button></li>
                </ul>

                <div class="tab-content">
                    <div class="tab-pane fade show active" id="tabAppts">
                        ${renderApptTable(profile.appointments)}
                    </div>
                    <div class="tab-pane fade" id="tabRecords">
                        ${renderRecordsTimeline(profile.medicalRecords)}
                    </div>
                    <div class="tab-pane fade" id="tabRx">
                        ${renderRxList(profile.prescriptions)}
                    </div>
                    <div class="tab-pane fade" id="tabBills">
                        ${renderBillsTable(profile.bills)}
                    </div>
                    <div class="tab-pane fade" id="tabDetails">
                        <div class="row g-3 small p-2">
                            <div class="col-md-4"><strong>Email:</strong> ${UI.escapeHtml(p.email || 'N/A')}</div>
                            <div class="col-md-4"><strong>Date of Birth:</strong> ${p.dateOfBirth}</div>
                            <div class="col-md-4"><strong>Address:</strong> ${UI.escapeHtml(p.address || 'N/A')}</div>
                            <div class="col-md-6"><strong>Emergency Contact:</strong> ${UI.escapeHtml(p.emergencyContactName || 'N/A')}</div>
                            <div class="col-md-6"><strong>Emergency Phone:</strong> ${UI.escapeHtml(p.emergencyContactPhone || 'N/A')}</div>
                        </div>
                    </div>
                </div>
            </div>
        `;

        const aiBtn = document.getElementById('genHistoryAiBtn');
        if (aiBtn) {
            aiBtn.addEventListener('click', async () => {
                try {
                    await Api.post(`/api/ai/summarize-history/${patientId}`);
                    UI.toast('AI Patient History Digest generated (Doctor Review Required)');
                    openProfile(patientId);
                } catch (err) {
                    UI.toast(err.message, 'danger');
                }
            });
        }
    }

    function renderAiSummariesCards(list, canClinical) {
        if (!list || list.length === 0) return '';
        return `
            <div class="card-saas p-3 border-primary border-opacity-25 bg-light">
                <h6 class="fw-bold text-primary mb-3"><i class="bi bi-stars me-1"></i>AI-Assisted Clinical Summaries (Doctor Approval Workflow)</h6>
                ${list.map(s => `
                    <div class="bg-white p-3 rounded-3 border mb-2">
                        <div class="d-flex justify-content-between align-items-center mb-2">
                            <div>
                                <span class="badge bg-info text-dark me-2">${UI.escapeHtml(s.summaryType)}</span>
                                ${UI.statusBadge(s.status)}
                                ${s.reviewedByDoctorName ? `<span class="small text-muted ms-2">Reviewed by ${UI.escapeHtml(s.reviewedByDoctorName)}</span>` : ''}
                            </div>
                            ${canClinical && s.status === 'PENDING_REVIEW' ? `
                                <div class="d-flex gap-1">
                                    <button class="btn btn-sm btn-success" onclick="window.PatientsModule.reviewAi(${s.id}, 'APPROVED', ${s.patientId})"><i class="bi bi-check-lg"></i> Approve</button>
                                    <button class="btn btn-sm btn-outline-danger" onclick="window.PatientsModule.reviewAi(${s.id}, 'REJECTED', ${s.patientId})"><i class="bi bi-x-lg"></i> Reject</button>
                                </div>
                            ` : ''}
                        </div>
                        <p class="small mb-2">${UI.escapeHtml(s.generatedSummary)}</p>
                        <pre class="small bg-light p-2 rounded mb-0 text-secondary" style="white-space: pre-wrap;">${UI.escapeHtml(s.highlightedPoints || '')}</pre>
                    </div>
                `).join('')}
            </div>
        `;
    }

    async function reviewAi(summaryId, status, patientId) {
        try {
            await Api.put(`/api/ai/summaries/${summaryId}/review?status=${status}`);
            UI.toast(`AI Summary ${status.toLowerCase()}`);
            openProfile(patientId);
        } catch (err) {
            UI.toast(err.message, 'danger');
        }
    }

    function renderApptTable(appts) {
        if (!appts.length) return `<p class="text-muted small mb-0">No appointments recorded.</p>`;
        return `<div class="table-responsive"><table class="table table-sm mb-0"><thead><tr><th>Appt No</th><th>Date</th><th>Time</th><th>Doctor</th><th>Department</th><th>Status</th><th>Reason</th></tr></thead><tbody>
            ${appts.map(a => `<tr>
                <td class="fw-semibold">${UI.escapeHtml(a.appointmentNumber)}</td>
                <td>${a.appointmentDate}</td>
                <td>${a.appointmentTime}</td>
                <td>${UI.escapeHtml(a.doctor?.fullName || '')}</td>
                <td>${UI.escapeHtml(a.department?.name || '')}</td>
                <td>${UI.statusBadge(a.status)}</td>
                <td>${UI.escapeHtml(a.reason || '')}</td>
            </tr>`).join('')}
        </tbody></table></div>`;
    }

    function renderRecordsTimeline(records) {
        if (!records.length) return `<p class="text-muted small mb-0">No medical records recorded.</p>`;
        return records.map(r => `
            <div class="border rounded-3 p-3 mb-2">
                <div class="d-flex justify-content-between small text-muted mb-1">
                    <strong>${UI.escapeHtml(r.recordNumber)} • Visit: ${r.visitDate}</strong>
                    <span>Doctor: ${UI.escapeHtml(r.doctor?.fullName || '')}</span>
                </div>
                <div class="small"><strong>Diagnosis:</strong> ${UI.escapeHtml(r.diagnosis)}</div>
                <div class="small"><strong>Symptoms:</strong> ${UI.escapeHtml(r.symptoms)}</div>
                <div class="small text-muted"><strong>Treatment:</strong> ${UI.escapeHtml(r.treatmentNotes || 'N/A')}</div>
                <div class="small text-primary"><strong>Follow-up:</strong> ${UI.escapeHtml(r.followUpRecommendations || 'N/A')}</div>
            </div>
        `).join('');
    }

    function renderRxList(list) {
        if (!list.length) return `<p class="text-muted small mb-0">No prescriptions issued.</p>`;
        return list.map(rx => `
            <div class="border rounded-3 p-3 mb-2">
                <div class="d-flex justify-content-between small fw-bold mb-2">
                    <span>${UI.escapeHtml(rx.prescriptionNumber)} — Date: ${rx.prescriptionDate}</span>
                    <span>Dr: ${UI.escapeHtml(rx.doctor?.fullName || '')}</span>
                </div>
                <ul class="small mb-1">
                    ${(rx.prescriptionItems || []).map(i => `<li><strong>${UI.escapeHtml(i.medicineName)}</strong> (${UI.escapeHtml(i.dosage)}) — ${UI.escapeHtml(i.frequency)} for ${UI.escapeHtml(i.duration)} <em>${UI.escapeHtml(i.instructions || '')}</em></li>`).join('')}
                </ul>
                <div class="small text-muted">Advice: ${UI.escapeHtml(rx.generalAdvice || 'None')}</div>
            </div>
        `).join('');
    }

    function renderBillsTable(bills) {
        if (!bills.length) return `<p class="text-muted small mb-0">No bills generated.</p>`;
        return `<div class="table-responsive"><table class="table table-sm mb-0"><thead><tr><th>Bill No</th><th>Date</th><th>Total</th><th>Paid</th><th>Balance</th><th>Status</th></tr></thead><tbody>
            ${bills.map(b => `<tr>
                <td class="fw-semibold">${UI.escapeHtml(b.billNumber)}</td>
                <td>${b.billDate}</td>
                <td>${UI.formatCurrency(b.totalAmount)}</td>
                <td class="text-success">${UI.formatCurrency(b.paidAmount)}</td>
                <td class="text-danger">${UI.formatCurrency(b.remainingBalance)}</td>
                <td>${UI.statusBadge(b.paymentStatus)}</td>
            </tr>`).join('')}
        </tbody></table></div>`;
    }

    function openEdit(patientId) {
        window.App.setPageTitle('Edit Patient');
        renderForm(patientId);
    }

    function deletePatient(id, name) {
        UI.confirm('Delete Patient', `Are you sure you want to delete patient "${name}"? Patients with existing records/bills cannot be deleted due to referential integrity.`, async () => {
            try {
                await Api.del(`/api/patients/${id}`);
                UI.toast('Patient deleted');
                renderList();
            } catch (err) {
                UI.toast(err.message, 'danger');
            }
        });
    }

    return { renderList, renderForm, openProfile, openEdit, deletePatient, reviewAi };
})();
