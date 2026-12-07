// Medical Records & Prescriptions Module
window.ClinicalModule = (() => {
    let cachedRecords = [];
    let cachedPrescriptions = [];

    // ==================== MEDICAL RECORDS ====================
    async function renderMedicalRecords() {
        const container = document.getElementById('mainContent');
        const canEdit = AuthStore.hasRole('ROLE_ADMIN', 'ROLE_DOCTOR');
        const records = await Api.get('/api/medical-records');
        cachedRecords = records;

        container.innerHTML = `
            <div class="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
                <div>
                    <h4 class="fw-bold mb-1">Medical Records</h4>
                    <div class="text-muted small">Clinical consultations, symptoms, diagnoses, treatment notes, and AI-assisted summaries</div>
                </div>
                ${canEdit ? `<button class="btn btn-primary" id="addRecordBtn"><i class="bi bi-file-earmark-plus me-1"></i> New Medical Record</button>` : ''}
            </div>

            <div class="card-saas p-3 mb-3">
                <input type="text" class="form-control" id="recordSearchInput" placeholder="Filter records by patient name, record number, diagnosis, or doctor...">
            </div>

            <div class="card-saas p-3">
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead>
                            <tr>
                                <th>Record No</th>
                                <th>Visit Date</th>
                                <th>Patient</th>
                                <th>Doctor</th>
                                <th>Diagnosis</th>
                                <th class="text-end">Actions</th>
                            </tr>
                        </thead>
                        <tbody id="recordsTableBody"></tbody>
                    </table>
                </div>
            </div>
        `;

        renderRecordRows(records, canEdit);

        document.getElementById('recordSearchInput').addEventListener('input', (e) => {
            const q = e.target.value.trim().toLowerCase();
            const filtered = cachedRecords.filter(r =>
                r.recordNumber.toLowerCase().includes(q) ||
                r.patientName.toLowerCase().includes(q) ||
                r.doctorName.toLowerCase().includes(q) ||
                r.diagnosis.toLowerCase().includes(q)
            );
            renderRecordRows(filtered, canEdit);
        });

        if (canEdit) {
            document.getElementById('addRecordBtn').addEventListener('click', () => openRecordModal());
        }
    }

    function renderRecordRows(list, canEdit) {
        const tbody = document.getElementById('recordsTableBody');
        if (!list.length) {
            tbody.innerHTML = `<tr><td colspan="6" class="text-center py-4 text-muted">No medical records found.</td></tr>`;
            return;
        }
        tbody.innerHTML = list.map(r => `
            <tr>
                <td><span class="fw-semibold text-primary">${UI.escapeHtml(r.recordNumber)}</span></td>
                <td>${r.visitDate}</td>
                <td>
                    <a href="javascript:void(0)" class="fw-semibold text-decoration-none" onclick="window.PatientsModule.openProfile(${r.patientId})">${UI.escapeHtml(r.patientName)}</a>
                    <div class="small text-muted">${UI.escapeHtml(r.patientRegNo)}</div>
                </td>
                <td>
                    <div>${UI.escapeHtml(r.doctorName)}</div>
                    <div class="small text-muted">${UI.escapeHtml(r.doctorSpecialization)}</div>
                </td>
                <td class="small" style="max-width: 260px;">${UI.escapeHtml(r.diagnosis)}</td>
                <td class="text-end text-nowrap">
                    <button class="btn btn-sm btn-outline-primary me-1" onclick="window.ClinicalModule.viewRecord(${r.id})">
                        <i class="bi bi-eye me-1"></i> View / AI
                    </button>
                    ${canEdit ? `<button class="btn btn-sm btn-outline-secondary" onclick="window.ClinicalModule.openRecordModal(${r.id})"><i class="bi bi-pencil"></i></button>` : ''}
                </td>
            </tr>
        `).join('');
    }

    async function viewRecord(id) {
        const r = await Api.get(`/api/medical-records/${id}`);
        const summaries = await Api.get(`/api/ai/summaries/patient/${r.patientId}`);
        const matchingAi = summaries.filter(s => s.medicalRecordId === r.id);
        const canClinical = AuthStore.hasRole('ROLE_ADMIN', 'ROLE_DOCTOR');

        const html = `
            <div class="row g-3 mb-3">
                <div class="col-md-6">
                    <div class="p-3 bg-light rounded-3 h-100">
                        <div class="small text-muted fw-bold text-uppercase mb-1">Patient Information</div>
                        <div class="fw-bold">${UI.escapeHtml(r.patientName)} (${UI.escapeHtml(r.patientRegNo)})</div>
                        <div class="small">Blood Group: <strong>${UI.escapeHtml(r.patientBloodGroup || 'N/A')}</strong></div>
                        <div class="small text-danger">Allergies: ${UI.escapeHtml(r.patientAllergies || 'None known')}</div>
                    </div>
                </div>
                <div class="col-md-6">
                    <div class="p-3 bg-light rounded-3 h-100">
                        <div class="small text-muted fw-bold text-uppercase mb-1">Consultation Metadata</div>
                        <div class="fw-bold">${UI.escapeHtml(r.doctorName)} (${UI.escapeHtml(r.doctorSpecialization)})</div>
                        <div class="small">Visit Date: <strong>${r.visitDate}</strong></div>
                        <div class="small">Record No: <strong>${UI.escapeHtml(r.recordNumber)}</strong></div>
                    </div>
                </div>
            </div>

            <div class="border rounded-3 p-3 mb-3">
                <h6 class="fw-bold text-dark mb-2">Original Clinical Notes</h6>
                <p class="small mb-2"><strong>Symptoms:</strong> ${UI.escapeHtml(r.symptoms)}</p>
                <p class="small mb-2"><strong>Diagnosis:</strong> ${UI.escapeHtml(r.diagnosis)}</p>
                <p class="small mb-2"><strong>Treatment Notes:</strong> ${UI.escapeHtml(r.treatmentNotes || 'N/A')}</p>
                <p class="small mb-0 text-primary"><strong>Follow-up Recommendations:</strong> ${UI.escapeHtml(r.followUpRecommendations || 'None')}</p>
            </div>

            <div class="border rounded-3 p-3 bg-light">
                <div class="d-flex justify-content-between align-items-center mb-2">
                    <h6 class="fw-bold text-primary mb-0"><i class="bi bi-stars me-1"></i>AI-Assisted Summary &amp; Highlights</h6>
                    ${canClinical ? `<button class="btn btn-sm btn-primary" id="modalAiSummarizeBtn"><i class="bi bi-magic me-1"></i> Generate AI Summary</button>` : ''}
                </div>
                <div id="modalAiSummaryBox">
                    ${matchingAi.length === 0 ? `<p class="small text-muted mb-0">No AI summary generated for this record yet. AI summaries require doctor review and approval.</p>` :
                        matchingAi.map(s => `
                            <div class="bg-white p-3 rounded-3 border mb-2">
                                <div class="d-flex justify-content-between align-items-center mb-2">
                                    <div>${UI.statusBadge(s.status)} ${s.reviewedByDoctorName ? `<span class="small text-muted ms-2">By ${UI.escapeHtml(s.reviewedByDoctorName)}</span>` : ''}</div>
                                    ${canClinical && s.status === 'PENDING_REVIEW' ? `
                                        <div class="d-flex gap-1">
                                            <button class="btn btn-sm btn-success" onclick="window.ClinicalModule.reviewRecordAi(${s.id}, 'APPROVED', ${r.id})">Approve</button>
                                            <button class="btn btn-sm btn-outline-danger" onclick="window.ClinicalModule.reviewRecordAi(${s.id}, 'REJECTED', ${r.id})">Reject</button>
                                        </div>
                                    ` : ''}
                                </div>
                                <p class="small mb-2">${UI.escapeHtml(s.generatedSummary)}</p>
                                <pre class="small bg-light p-2 rounded mb-0" style="white-space: pre-wrap;">${UI.escapeHtml(s.highlightedPoints || '')}</pre>
                            </div>
                        `).join('')
                    }
                </div>
            </div>
        `;

        UI.openModal(`Medical Record — ${r.recordNumber}`, html);

        const aiBtn = document.getElementById('modalAiSummarizeBtn');
        if (aiBtn) {
            aiBtn.addEventListener('click', async () => {
                try {
                    await Api.post(`/api/ai/summarize-record/${r.id}`);
                    UI.toast('AI summary generated (Pending Doctor Review)');
                    viewRecord(r.id);
                } catch (err) {
                    UI.toast(err.message, 'danger');
                }
            });
        }
    }

    async function reviewRecordAi(summaryId, status, recordId) {
        try {
            await Api.put(`/api/ai/summaries/${summaryId}/review?status=${status}`);
            UI.toast(`Summary ${status.toLowerCase()}`);
            viewRecord(recordId);
        } catch (err) {
            UI.toast(err.message, 'danger');
        }
    }

    async function openRecordModal(recordId = null, prePatientId = null, preDoctorId = null, preApptId = null) {
        const [patients, doctors] = await Promise.all([Api.get('/api/patients'), Api.get('/api/doctors')]);
        const rec = recordId ? cachedRecords.find(x => x.id === recordId) : null;
        const today = new Date().toISOString().split('T')[0];

        const selPatient = rec?.patientId || prePatientId || '';
        const selDoctor = rec?.doctorId || preDoctorId || '';

        const html = `
            <form id="medRecordForm">
                <div class="row g-3">
                    <div class="col-md-5">
                        <label class="form-label small fw-semibold">Patient *</label>
                        <select class="form-select" id="mrPatient" ${rec ? 'disabled' : ''} required>
                            <option value="">-- Select Patient --</option>
                            ${patients.map(p => `<option value="${p.id}" ${String(selPatient) === String(p.id) ? 'selected' : ''}>${UI.escapeHtml(p.fullName)} (${UI.escapeHtml(p.patientRegNo)})</option>`).join('')}
                        </select>
                    </div>
                    <div class="col-md-4">
                        <label class="form-label small fw-semibold">Doctor *</label>
                        <select class="form-select" id="mrDoctor" ${rec ? 'disabled' : ''} required>
                            <option value="">-- Select Doctor --</option>
                            ${doctors.map(d => `<option value="${d.id}" ${String(selDoctor) === String(d.id) ? 'selected' : ''}>${UI.escapeHtml(d.fullName)}</option>`).join('')}
                        </select>
                    </div>
                    <div class="col-md-3">
                        <label class="form-label small fw-semibold">Visit Date *</label>
                        <input type="date" class="form-control" id="mrDate" value="${rec?.visitDate || today}" required>
                    </div>
                    <div class="col-12">
                        <label class="form-label small fw-semibold">Symptoms *</label>
                        <textarea class="form-control" id="mrSymptoms" rows="2" required>${UI.escapeHtml(rec?.symptoms || '')}</textarea>
                    </div>
                    <div class="col-12">
                        <label class="form-label small fw-semibold">Diagnosis *</label>
                        <textarea class="form-control" id="mrDiagnosis" rows="2" required>${UI.escapeHtml(rec?.diagnosis || '')}</textarea>
                    </div>
                    <div class="col-12">
                        <label class="form-label small fw-semibold">Treatment Notes</label>
                        <textarea class="form-control" id="mrTreatment" rows="2">${UI.escapeHtml(rec?.treatmentNotes || '')}</textarea>
                    </div>
                    <div class="col-12">
                        <label class="form-label small fw-semibold">Follow-up Recommendations</label>
                        <textarea class="form-control" id="mrFollowUp" rows="2">${UI.escapeHtml(rec?.followUpRecommendations || '')}</textarea>
                    </div>
                </div>
                <div class="mt-4 d-flex justify-content-end gap-2">
                    <button type="button" class="btn btn-light" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn btn-primary">${rec ? 'Update Record' : 'Save Medical Record'}</button>
                </div>
            </form>
        `;

        UI.openModal(rec ? `Edit Record ${rec.recordNumber}` : 'Create Medical Record', html);
        document.getElementById('medRecordForm').addEventListener('submit', async (e) => {
            e.preventDefault();
            const payload = {
                patientId: Number(document.getElementById('mrPatient').value),
                doctorId: Number(document.getElementById('mrDoctor').value),
                appointmentId: rec ? rec.appointmentId : preApptId,
                visitDate: document.getElementById('mrDate').value,
                symptoms: document.getElementById('mrSymptoms').value.trim(),
                diagnosis: document.getElementById('mrDiagnosis').value.trim(),
                treatmentNotes: document.getElementById('mrTreatment').value.trim(),
                followUpRecommendations: document.getElementById('mrFollowUp').value.trim()
            };
            try {
                if (rec) {
                    await Api.put(`/api/medical-records/${rec.id}`, payload);
                    UI.toast('Medical record updated');
                } else {
                    await Api.post('/api/medical-records', payload);
                    UI.toast('Medical record saved');
                }
                UI.closeModal();
                renderMedicalRecords();
            } catch (err) {
                UI.toast(err.message, 'danger');
            }
        });
    }

    function openCreateRecordForAppt(apptId, patientId, doctorId) {
        openRecordModal(null, patientId, doctorId, apptId);
    }

    // ==================== PRESCRIPTIONS ====================
    async function renderPrescriptions() {
        const container = document.getElementById('mainContent');
        const canCreate = AuthStore.hasRole('ROLE_ADMIN', 'ROLE_DOCTOR');
        const list = await Api.get('/api/prescriptions');
        cachedPrescriptions = list;

        container.innerHTML = `
            <div class="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
                <div>
                    <h4 class="fw-bold mb-1">Prescriptions</h4>
                    <div class="text-muted small">Authorized digital prescriptions with dosage instructions and print slips</div>
                </div>
                ${canCreate ? `<button class="btn btn-primary" id="createRxBtn"><i class="bi bi-capsule me-1"></i> Write Prescription</button>` : ''}
            </div>

            <div class="card-saas p-3">
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead>
                            <tr>
                                <th>Rx Number</th>
                                <th>Date</th>
                                <th>Patient</th>
                                <th>Prescribed By</th>
                                <th>Medicines</th>
                                <th class="text-end">Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            ${list.length === 0 ? `<tr><td colspan="6" class="text-center py-4 text-muted">No prescriptions found.</td></tr>` :
                                list.map(rx => `
                                    <tr>
                                        <td><span class="fw-semibold text-primary">${UI.escapeHtml(rx.prescriptionNumber)}</span></td>
                                        <td>${rx.prescriptionDate}</td>
                                        <td>
                                            <a href="javascript:void(0)" class="fw-semibold text-decoration-none" onclick="window.PatientsModule.openProfile(${rx.patientId})">${UI.escapeHtml(rx.patientName)}</a>
                                            <div class="small text-muted">${UI.escapeHtml(rx.patientRegNo)}</div>
                                        </td>
                                        <td>
                                            <div>${UI.escapeHtml(rx.doctorName)}</div>
                                            <div class="small text-muted">${UI.escapeHtml(rx.doctorSpecialization)}</div>
                                        </td>
                                        <td><span class="badge bg-info bg-opacity-10 text-info">${(rx.prescriptionItems || []).length} Medicine(s)</span></td>
                                        <td class="text-end">
                                            <button class="btn btn-sm btn-outline-primary me-1" onclick="window.ClinicalModule.viewPrescription(${rx.id})"><i class="bi bi-eye"></i> View</button>
                                            <button class="btn btn-sm btn-outline-dark" onclick="window.ClinicalModule.printPrescription(${rx.id})"><i class="bi bi-printer"></i> Print</button>
                                        </td>
                                    </tr>
                                `).join('')
                            }
                        </tbody>
                    </table>
                </div>
            </div>
        `;

        if (canCreate) {
            document.getElementById('createRxBtn').addEventListener('click', () => openCreateRxModal());
        }
    }

    async function viewPrescription(id) {
        const rx = await Api.get(`/api/prescriptions/${id}`);
        const html = `
            <div class="d-flex justify-content-between border-bottom pb-2 mb-3">
                <div>
                    <h5 class="fw-bold mb-0">${UI.escapeHtml(rx.patientName)}</h5>
                    <div class="small text-muted">${UI.escapeHtml(rx.patientRegNo)} • ${rx.patientAge} yrs / ${UI.escapeHtml(rx.patientGender)}</div>
                </div>
                <div class="text-end">
                    <div class="fw-bold text-primary">${UI.escapeHtml(rx.prescriptionNumber)}</div>
                    <div class="small text-muted">Date: ${rx.prescriptionDate}</div>
                </div>
            </div>
            <div class="small mb-3"><strong>Doctor:</strong> ${UI.escapeHtml(rx.doctorName)} (${UI.escapeHtml(rx.doctorQualification)})</div>
            <table class="table table-bordered table-sm">
                <thead><tr><th>Medicine</th><th>Dosage</th><th>Frequency</th><th>Duration</th><th>Instructions</th></tr></thead>
                <tbody>
                    ${(rx.prescriptionItems || []).map(i => `
                        <tr>
                            <td class="fw-semibold">${UI.escapeHtml(i.medicineName)}</td>
                            <td>${UI.escapeHtml(i.dosage)}</td>
                            <td>${UI.escapeHtml(i.frequency)}</td>
                            <td>${UI.escapeHtml(i.duration)}</td>
                            <td>${UI.escapeHtml(i.instructions || '')}</td>
                        </tr>
                    `).join('')}
                </tbody>
            </table>
            <div class="p-2 bg-light rounded small"><strong>General Advice:</strong> ${UI.escapeHtml(rx.generalAdvice || 'None')}</div>
        `;
        const footer = `<button class="btn btn-dark btn-sm" onclick="window.ClinicalModule.printPrescription(${rx.id})"><i class="bi bi-printer me-1"></i> Print Prescription</button>`;
        UI.openModal(`Prescription ${rx.prescriptionNumber}`, html, footer);
    }

    async function printPrescription(id) {
        const rx = await Api.get(`/api/prescriptions/${id}`);
        const html = `
            <div style="font-family: Arial, sans-serif; max-width: 780px; margin: auto; border: 1px solid #ccc; padding: 28px;">
                <div style="display:flex; justify-content:space-between; border-bottom: 2px solid #0284c7; padding-bottom: 12px; margin-bottom: 16px;">
                    <div>
                        <h2 style="margin:0; color:#0284c7;">MedCore Smart Hospital</h2>
                        <div style="font-size:12px; color:#555;">Smart Healthcare &amp; Clinical Records Center</div>
                    </div>
                    <div style="text-align:right; font-size:13px;">
                        <div><strong>${UI.escapeHtml(rx.doctorName)}</strong></div>
                        <div>${UI.escapeHtml(rx.doctorQualification)}</div>
                        <div>${UI.escapeHtml(rx.doctorSpecialization)}</div>
                    </div>
                </div>
                <div style="display:flex; justify-content:space-between; font-size:13px; margin-bottom:16px; background:#f8fafc; padding:10px;">
                    <div>
                        <div><strong>Patient:</strong> ${UI.escapeHtml(rx.patientName)} (${UI.escapeHtml(rx.patientRegNo)})</div>
                        <div><strong>Age / Gender:</strong> ${rx.patientAge} yrs / ${UI.escapeHtml(rx.patientGender)}</div>
                    </div>
                    <div style="text-align:right;">
                        <div><strong>Rx No:</strong> ${UI.escapeHtml(rx.prescriptionNumber)}</div>
                        <div><strong>Date:</strong> ${rx.prescriptionDate}</div>
                    </div>
                </div>
                <h3 style="margin: 8px 0; color:#0f172a;">Rx</h3>
                <table style="width:100%; border-collapse:collapse; font-size:13px; margin-bottom:16px;">
                    <thead>
                        <tr style="background:#e0f2fe;">
                            <th style="border:1px solid #cbd5e1; padding:8px; text-align:left;">Medicine</th>
                            <th style="border:1px solid #cbd5e1; padding:8px; text-align:left;">Dosage</th>
                            <th style="border:1px solid #cbd5e1; padding:8px; text-align:left;">Frequency</th>
                            <th style="border:1px solid #cbd5e1; padding:8px; text-align:left;">Duration</th>
                            <th style="border:1px solid #cbd5e1; padding:8px; text-align:left;">Instructions</th>
                        </tr>
                    </thead>
                    <tbody>
                        ${(rx.prescriptionItems || []).map(i => `
                            <tr>
                                <td style="border:1px solid #cbd5e1; padding:8px;"><strong>${UI.escapeHtml(i.medicineName)}</strong></td>
                                <td style="border:1px solid #cbd5e1; padding:8px;">${UI.escapeHtml(i.dosage)}</td>
                                <td style="border:1px solid #cbd5e1; padding:8px;">${UI.escapeHtml(i.frequency)}</td>
                                <td style="border:1px solid #cbd5e1; padding:8px;">${UI.escapeHtml(i.duration)}</td>
                                <td style="border:1px solid #cbd5e1; padding:8px;">${UI.escapeHtml(i.instructions || '')}</td>
                            </tr>
                        `).join('')}
                    </tbody>
                </table>
                <div style="font-size:13px; margin-bottom:32px;"><strong>General Advice:</strong> ${UI.escapeHtml(rx.generalAdvice || 'Follow standard medication schedule.')}</div>
                <div style="text-align:right; font-size:13px; border-top:1px dashed #ccc; padding-top:12px;">
                    <div><strong>Authorized Signature</strong></div>
                    <div>${UI.escapeHtml(rx.doctorName)}</div>
                </div>
            </div>
        `;
        UI.printHtml(html);
    }

    async function openCreateRxModal(prePatientId = null, preDoctorId = null, preApptId = null) {
        const [patients, doctors] = await Promise.all([Api.get('/api/patients'), Api.get('/api/doctors')]);
        const today = new Date().toISOString().split('T')[0];

        const html = `
            <form id="rxForm">
                <div class="row g-3 mb-3">
                    <div class="col-md-5">
                        <label class="form-label small fw-semibold">Patient *</label>
                        <select class="form-select" id="rxPatient" required>
                            <option value="">-- Select Patient --</option>
                            ${patients.map(p => `<option value="${p.id}" ${String(prePatientId || '') === String(p.id) ? 'selected' : ''}>${UI.escapeHtml(p.fullName)} (${UI.escapeHtml(p.patientRegNo)})</option>`).join('')}
                        </select>
                    </div>
                    <div class="col-md-4">
                        <label class="form-label small fw-semibold">Doctor *</label>
                        <select class="form-select" id="rxDoctor" required>
                            <option value="">-- Select Doctor --</option>
                            ${doctors.map(d => `<option value="${d.id}" ${String(preDoctorId || '') === String(d.id) ? 'selected' : ''}>${UI.escapeHtml(d.fullName)}</option>`).join('')}
                        </select>
                    </div>
                    <div class="col-md-3">
                        <label class="form-label small fw-semibold">Date *</label>
                        <input type="date" class="form-control" id="rxDate" value="${today}" required>
                    </div>
                </div>

                <div class="d-flex justify-content-between align-items-center mb-2">
                    <span class="small fw-bold text-uppercase text-muted">Medicines</span>
                    <button type="button" class="btn btn-sm btn-outline-primary" id="addRxRowBtn"><i class="bi bi-plus"></i> Add Medicine</button>
                </div>
                <div id="rxItemsContainer" class="mb-3"></div>

                <div class="mb-3">
                    <label class="form-label small fw-semibold">General Advice</label>
                    <textarea class="form-control" id="rxAdvice" rows="2" placeholder="Diet, hydration, rest, or follow-up instructions"></textarea>
                </div>

                <div class="d-flex justify-content-end gap-2">
                    <button type="button" class="btn btn-light" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn btn-primary">Generate Prescription</button>
                </div>
            </form>
        `;

        UI.openModal('Write New Prescription', html);

        const addRow = () => {
            const row = document.createElement('div');
            row.className = 'row g-2 mb-2 rx-item-row align-items-center';
            row.innerHTML = `
                <div class="col-md-3"><input type="text" class="form-control form-control-sm rx-med" placeholder="Medicine name *" required></div>
                <div class="col-md-2"><input type="text" class="form-control form-control-sm rx-dose" placeholder="Dosage (500mg) *" required></div>
                <div class="col-md-2"><input type="text" class="form-control form-control-sm rx-freq" placeholder="1-0-1 *" required></div>
                <div class="col-md-2"><input type="text" class="form-control form-control-sm rx-dur" placeholder="5 Days *" required></div>
                <div class="col-md-2"><input type="text" class="form-control form-control-sm rx-inst" placeholder="After food"></div>
                <div class="col-md-1 text-end"><button type="button" class="btn btn-sm btn-outline-danger remove-rx-row"><i class="bi bi-x"></i></button></div>
            `;
            row.querySelector('.remove-rx-row').addEventListener('click', () => row.remove());
            document.getElementById('rxItemsContainer').appendChild(row);
        };

        addRow();
        document.getElementById('addRxRowBtn').addEventListener('click', addRow);

        document.getElementById('rxForm').addEventListener('submit', async (e) => {
            e.preventDefault();
            const items = [];
            document.querySelectorAll('.rx-item-row').forEach(r => {
                items.push({
                    medicineName: r.querySelector('.rx-med').value.trim(),
                    dosage: r.querySelector('.rx-dose').value.trim(),
                    frequency: r.querySelector('.rx-freq').value.trim(),
                    duration: r.querySelector('.rx-dur').value.trim(),
                    instructions: r.querySelector('.rx-inst').value.trim()
                });
            });
            if (!items.length) { UI.toast('Add at least one medicine', 'warning'); return; }
            try {
                await Api.post('/api/prescriptions', {
                    patientId: Number(document.getElementById('rxPatient').value),
                    doctorId: Number(document.getElementById('rxDoctor').value),
                    appointmentId: preApptId,
                    prescriptionDate: document.getElementById('rxDate').value,
                    generalAdvice: document.getElementById('rxAdvice').value.trim(),
                    prescriptionItems: items
                });
                UI.toast('Prescription generated');
                UI.closeModal();
                renderPrescriptions();
            } catch (err) {
                UI.toast(err.message, 'danger');
            }
        });
    }

    function openCreateRxForAppt(apptId, patientId, doctorId) {
        openCreateRxModal(patientId, doctorId, apptId);
    }

    return {
        renderMedicalRecords, viewRecord, openRecordModal, openCreateRecordForAppt, reviewRecordAi,
        renderPrescriptions, viewPrescription, printPrescription, openCreateRxModal, openCreateRxForAppt
    };
})();
