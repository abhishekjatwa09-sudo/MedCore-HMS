// Billing & Payments Management Module
window.BillingModule = (() => {

    // ==================== BILLING ====================
    async function renderBilling() {
        const container = document.getElementById('mainContent');
        const bills = await Api.get('/api/billing');

        container.innerHTML = `
            <div class="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
                <div>
                    <h4 class="fw-bold mb-1">Billing &amp; Invoices</h4>
                    <div class="text-muted small">Generate itemized hospital bills, calculate taxes/discounts, and print invoices</div>
                </div>
                <button class="btn btn-primary" id="newBillBtn">
                    <i class="bi bi-receipt-cutoff me-1"></i> Generate New Bill
                </button>
            </div>

            <div class="card-saas p-3 mb-3">
                <div class="row g-2 align-items-end">
                    <div class="col-md-3">
                        <label class="form-label small fw-semibold mb-1">Payment Status</label>
                        <select class="form-select form-select-sm" id="billFilterStatus">
                            <option value="">All Statuses</option>
                            <option value="PENDING">PENDING</option>
                            <option value="PARTIALLY_PAID">PARTIALLY PAID</option>
                            <option value="PAID">PAID</option>
                        </select>
                    </div>
                    <div class="col-md-3">
                        <label class="form-label small fw-semibold mb-1">Start Date</label>
                        <input type="date" class="form-control form-control-sm" id="billFilterStart">
                    </div>
                    <div class="col-md-3">
                        <label class="form-label small fw-semibold mb-1">End Date</label>
                        <input type="date" class="form-control form-control-sm" id="billFilterEnd">
                    </div>
                    <div class="col-md-3 d-flex gap-1">
                        <button class="btn btn-sm btn-primary flex-grow-1" id="applyBillFilterBtn">Filter</button>
                        <button class="btn btn-sm btn-outline-secondary" id="resetBillFilterBtn">Reset</button>
                    </div>
                </div>
            </div>

            <div class="card-saas p-3">
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead>
                            <tr>
                                <th>Bill No</th>
                                <th>Date</th>
                                <th>Patient</th>
                                <th>Total</th>
                                <th>Paid</th>
                                <th>Balance</th>
                                <th>Status</th>
                                <th class="text-end">Actions</th>
                            </tr>
                        </thead>
                        <tbody id="billsTableBody"></tbody>
                    </table>
                </div>
            </div>
        `;

        renderBillRows(bills);

        document.getElementById('newBillBtn').addEventListener('click', () => openCreateBillModal());
        document.getElementById('applyBillFilterBtn').addEventListener('click', applyBillFilter);
        document.getElementById('resetBillFilterBtn').addEventListener('click', () => {
            document.getElementById('billFilterStatus').value = '';
            document.getElementById('billFilterStart').value = '';
            document.getElementById('billFilterEnd').value = '';
            applyBillFilter();
        });
    }

    async function applyBillFilter() {
        const params = new URLSearchParams();
        const st = document.getElementById('billFilterStatus').value;
        const sDate = document.getElementById('billFilterStart').value;
        const eDate = document.getElementById('billFilterEnd').value;
        if (st) params.append('status', st);
        if (sDate) params.append('startDate', sDate);
        if (eDate) params.append('endDate', eDate);

        const list = await Api.get(`/api/billing/filter?${params.toString()}`);
        renderBillRows(list);
    }

    function renderBillRows(list) {
        const tbody = document.getElementById('billsTableBody');
        if (!list.length) {
            tbody.innerHTML = `<tr><td colspan="8" class="text-center py-4 text-muted">No invoices found.</td></tr>`;
            return;
        }
        tbody.innerHTML = list.map(b => `
            <tr>
                <td><span class="fw-semibold text-primary">${UI.escapeHtml(b.billNumber)}</span></td>
                <td>${b.billDate}</td>
                <td>
                    <a href="javascript:void(0)" class="fw-semibold text-decoration-none" onclick="window.PatientsModule.openProfile(${b.patientId})">${UI.escapeHtml(b.patientName)}</a>
                    <div class="small text-muted">${UI.escapeHtml(b.patientRegNo)}</div>
                </td>
                <td class="fw-semibold">${UI.formatCurrency(b.totalAmount)}</td>
                <td class="text-success">${UI.formatCurrency(b.paidAmount)}</td>
                <td class="${Number(b.remainingBalance) > 0 ? 'text-danger fw-bold' : 'text-muted'}">${UI.formatCurrency(b.remainingBalance)}</td>
                <td>${UI.statusBadge(b.paymentStatus)}</td>
                <td class="text-end text-nowrap">
                    <button class="btn btn-sm btn-outline-primary me-1" onclick="window.BillingModule.viewBill(${b.id})" title="View Details"><i class="bi bi-eye"></i></button>
                    <button class="btn btn-sm btn-outline-dark me-1" onclick="window.BillingModule.printInvoice(${b.id})" title="Print Invoice"><i class="bi bi-printer"></i></button>
                    ${Number(b.remainingBalance) > 0 ? `<button class="btn btn-sm btn-success" onclick="window.BillingModule.openRecordPaymentModal(${b.id})"><i class="bi bi-cash"></i> Pay</button>` : ''}
                </td>
            </tr>
        `).join('');
    }

    async function viewBill(id) {
        const b = await Api.get(`/api/billing/${id}`);
        const html = `
            <div class="d-flex justify-content-between border-bottom pb-2 mb-3">
                <div>
                    <h5 class="fw-bold mb-0">${UI.escapeHtml(b.patientName)} (${UI.escapeHtml(b.patientRegNo)})</h5>
                    <div class="small text-muted">${UI.escapeHtml(b.patientPhone)} • ${UI.escapeHtml(b.patientAddress || '')}</div>
                </div>
                <div class="text-end">
                    <div class="fw-bold text-primary">${UI.escapeHtml(b.billNumber)}</div>
                    <div class="small text-muted">Date: ${b.billDate} • ${UI.statusBadge(b.paymentStatus)}</div>
                </div>
            </div>

            <div class="row g-2 mb-3 small text-center">
                <div class="col-3"><div class="p-2 bg-light rounded">Consultation<br><strong>${UI.formatCurrency(b.consultationCharges)}</strong></div></div>
                <div class="col-3"><div class="p-2 bg-light rounded">Procedures<br><strong>${UI.formatCurrency(b.procedureCharges)}</strong></div></div>
                <div class="col-3"><div class="p-2 bg-light rounded">Medicines<br><strong>${UI.formatCurrency(b.medicineCharges)}</strong></div></div>
                <div class="col-3"><div class="p-2 bg-light rounded">Other<br><strong>${UI.formatCurrency(b.otherCharges)}</strong></div></div>
            </div>

            ${(b.billItems && b.billItems.length) ? `
                <h6 class="small fw-bold text-uppercase text-muted">Itemized Breakdown</h6>
                <table class="table table-sm table-bordered mb-3">
                    <thead><tr><th>Type</th><th>Description</th><th>Qty</th><th>Unit Price</th><th>Total</th></tr></thead>
                    <tbody>
                        ${b.billItems.map(i => `<tr>
                            <td>${UI.escapeHtml(i.itemType)}</td>
                            <td>${UI.escapeHtml(i.itemDescription)}</td>
                            <td>${i.quantity}</td>
                            <td>${UI.formatCurrency(i.unitPrice)}</td>
                            <td>${UI.formatCurrency(i.totalPrice)}</td>
                        </tr>`).join('')}
                    </tbody>
                </table>
            ` : ''}

            <div class="row justify-content-end mb-3">
                <div class="col-md-5 small">
                    <div class="d-flex justify-content-between"><span>Subtotal:</span><span>${UI.formatCurrency(b.subtotal)}</span></div>
                    <div class="d-flex justify-content-between text-danger"><span>Discount:</span><span>- ${UI.formatCurrency(b.discountAmount)}</span></div>
                    <div class="d-flex justify-content-between"><span>Tax:</span><span>+ ${UI.formatCurrency(b.taxAmount)}</span></div>
                    <hr class="my-1">
                    <div class="d-flex justify-content-between fw-bold fs-6"><span>Net Total:</span><span>${UI.formatCurrency(b.totalAmount)}</span></div>
                    <div class="d-flex justify-content-between text-success"><span>Paid:</span><span>${UI.formatCurrency(b.paidAmount)}</span></div>
                    <div class="d-flex justify-content-between fw-bold text-danger"><span>Remaining Balance:</span><span>${UI.formatCurrency(b.remainingBalance)}</span></div>
                </div>
            </div>

            <h6 class="small fw-bold text-uppercase text-muted">Payment History</h6>
            ${(b.payments && b.payments.length) ? `
                <table class="table table-sm mb-0">
                    <thead><tr><th>Receipt</th><th>Date</th><th>Method</th><th>Ref</th><th>Amount</th></tr></thead>
                    <tbody>
                        ${b.payments.map(p => `<tr>
                            <td class="fw-semibold">${UI.escapeHtml(p.receiptNumber)}</td>
                            <td>${(p.paymentDate || '').replace('T', ' ').slice(0, 16)}</td>
                            <td>${UI.escapeHtml(p.paymentMethod)}</td>
                            <td>${UI.escapeHtml(p.transactionReference || '—')}</td>
                            <td class="text-success fw-semibold">${UI.formatCurrency(p.amountPaid)}</td>
                        </tr>`).join('')}
                    </tbody>
                </table>
            ` : `<p class="small text-muted mb-0">No payments recorded yet.</p>`}
        `;

        const footer = `
            <button class="btn btn-dark btn-sm" onclick="window.BillingModule.printInvoice(${b.id})"><i class="bi bi-printer me-1"></i> Print Invoice</button>
            ${Number(b.remainingBalance) > 0 ? `<button class="btn btn-success btn-sm" onclick="UI.closeModal(); window.BillingModule.openRecordPaymentModal(${b.id})"><i class="bi bi-cash me-1"></i> Record Payment</button>` : ''}
        `;
        UI.openModal(`Invoice ${b.billNumber}`, html, footer);
    }

    async function printInvoice(id) {
        const b = await Api.get(`/api/billing/${id}`);
        const html = `
            <div style="font-family: Arial, sans-serif; max-width: 780px; margin: auto; border: 1px solid #ccc; padding: 28px;">
                <div style="display:flex; justify-content:space-between; border-bottom: 2px solid #0284c7; padding-bottom: 12px; margin-bottom: 16px;">
                    <div>
                        <h2 style="margin:0; color:#0284c7;">MedCore Smart Hospital</h2>
                        <div style="font-size:12px; color:#555;">Tax Invoice &amp; Patient Billing Statement</div>
                    </div>
                    <div style="text-align:right; font-size:13px;">
                        <div><strong>Invoice No:</strong> ${UI.escapeHtml(b.billNumber)}</div>
                        <div><strong>Bill Date:</strong> ${b.billDate}</div>
                        <div><strong>Status:</strong> ${UI.escapeHtml(b.paymentStatus)}</div>
                    </div>
                </div>
                <div style="margin-bottom: 16px; background:#f8fafc; padding:10px; font-size:13px;">
                    <div><strong>Billed To:</strong> ${UI.escapeHtml(b.patientName)} (${UI.escapeHtml(b.patientRegNo)})</div>
                    <div><strong>Phone:</strong> ${UI.escapeHtml(b.patientPhone)} | <strong>Address:</strong> ${UI.escapeHtml(b.patientAddress || 'N/A')}</div>
                </div>
                <table style="width:100%; border-collapse:collapse; font-size:13px; margin-bottom:16px;">
                    <thead>
                        <tr style="background:#e0f2fe;">
                            <th style="border:1px solid #cbd5e1; padding:8px; text-align:left;">Category / Description</th>
                            <th style="border:1px solid #cbd5e1; padding:8px; text-align:right;">Amount (Rs.)</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr><td style="border:1px solid #cbd5e1; padding:8px;">Consultation Charges</td><td style="border:1px solid #cbd5e1; padding:8px; text-align:right;">${Number(b.consultationCharges).toFixed(2)}</td></tr>
                        <tr><td style="border:1px solid #cbd5e1; padding:8px;">Procedure / Lab Charges</td><td style="border:1px solid #cbd5e1; padding:8px; text-align:right;">${Number(b.procedureCharges).toFixed(2)}</td></tr>
                        <tr><td style="border:1px solid #cbd5e1; padding:8px;">Medicine / Pharmacy Charges</td><td style="border:1px solid #cbd5e1; padding:8px; text-align:right;">${Number(b.medicineCharges).toFixed(2)}</td></tr>
                        <tr><td style="border:1px solid #cbd5e1; padding:8px;">Other Charges</td><td style="border:1px solid #cbd5e1; padding:8px; text-align:right;">${Number(b.otherCharges).toFixed(2)}</td></tr>
                    </tbody>
                </table>
                <div style="width:280px; margin-left:auto; font-size:13px;">
                    <div style="display:flex; justify-content:space-between; padding:3px 0;"><span>Subtotal:</span><span>Rs. ${Number(b.subtotal).toFixed(2)}</span></div>
                    <div style="display:flex; justify-content:space-between; padding:3px 0;"><span>Discount:</span><span>- Rs. ${Number(b.discountAmount).toFixed(2)}</span></div>
                    <div style="display:flex; justify-content:space-between; padding:3px 0;"><span>Tax:</span><span>+ Rs. ${Number(b.taxAmount).toFixed(2)}</span></div>
                    <div style="display:flex; justify-content:space-between; padding:6px 0; border-top:1px solid #333; font-weight:bold; font-size:15px;"><span>Total Amount:</span><span>Rs. ${Number(b.totalAmount).toFixed(2)}</span></div>
                    <div style="display:flex; justify-content:space-between; padding:3px 0; color:green;"><span>Paid Amount:</span><span>Rs. ${Number(b.paidAmount).toFixed(2)}</span></div>
                    <div style="display:flex; justify-content:space-between; padding:3px 0; color:#b91c1c; font-weight:bold;"><span>Balance Due:</span><span>Rs. ${Number(b.remainingBalance).toFixed(2)}</span></div>
                </div>
                <div style="margin-top:32px; font-size:12px; color:#666; border-top:1px dashed #ccc; padding-top:10px;">
                    Thank you for choosing MedCore Smart Hospital. This is a computer-generated invoice.
                </div>
            </div>
        `;
        UI.printHtml(html);
    }

    async function openCreateBillModal(preApptId = null, prePatientId = null) {
        const patients = await Api.get('/api/patients');
        const today = new Date().toISOString().split('T')[0];

        const html = `
            <form id="billForm">
                <div class="row g-3 mb-3">
                    <div class="col-md-8">
                        <label class="form-label small fw-semibold">Patient *</label>
                        <select class="form-select" id="billPatient" required>
                            <option value="">-- Select Patient --</option>
                            ${patients.map(p => `<option value="${p.id}" ${String(prePatientId || '') === String(p.id) ? 'selected' : ''}>${UI.escapeHtml(p.fullName)} (${UI.escapeHtml(p.patientRegNo)})</option>`).join('')}
                        </select>
                    </div>
                    <div class="col-md-4">
                        <label class="form-label small fw-semibold">Bill Date *</label>
                        <input type="date" class="form-control" id="billDate" value="${today}" required>
                    </div>
                </div>

                <div class="row g-2 mb-3">
                    <div class="col-md-3">
                        <label class="form-label small fw-semibold">Consultation (Rs.)</label>
                        <input type="number" step="0.01" min="0" class="form-control bill-calc" id="billConsult" value="500">
                    </div>
                    <div class="col-md-3">
                        <label class="form-label small fw-semibold">Procedure / Lab (Rs.)</label>
                        <input type="number" step="0.01" min="0" class="form-control bill-calc" id="billProc" value="0">
                    </div>
                    <div class="col-md-3">
                        <label class="form-label small fw-semibold">Medicine (Rs.)</label>
                        <input type="number" step="0.01" min="0" class="form-control bill-calc" id="billMed" value="0">
                    </div>
                    <div class="col-md-3">
                        <label class="form-label small fw-semibold">Other (Rs.)</label>
                        <input type="number" step="0.01" min="0" class="form-control bill-calc" id="billOther" value="0">
                    </div>
                </div>

                <div class="row g-2 mb-3">
                    <div class="col-md-4">
                        <label class="form-label small fw-semibold">Discount (Rs.)</label>
                        <input type="number" step="0.01" min="0" class="form-control bill-calc" id="billDiscount" value="0">
                    </div>
                    <div class="col-md-4">
                        <label class="form-label small fw-semibold">Tax (Rs.)</label>
                        <input type="number" step="0.01" min="0" class="form-control bill-calc" id="billTax" value="0">
                    </div>
                    <div class="col-md-4">
                        <label class="form-label small fw-semibold">Calculated Net Total</label>
                        <input type="text" class="form-control bg-light fw-bold text-primary" id="billNetTotalPreview" value="Rs. 500.00" readonly>
                    </div>
                </div>

                <div class="mb-3">
                    <label class="form-label small fw-semibold">Notes</label>
                    <textarea class="form-control" id="billNotes" rows="2" placeholder="Optional billing notes..."></textarea>
                </div>

                <div class="d-flex justify-content-end gap-2">
                    <button type="button" class="btn btn-light" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn btn-primary">Generate Invoice</button>
                </div>
            </form>
        `;

        UI.openModal('Generate Patient Bill', html);

        const recalc = () => {
            const c = Number(document.getElementById('billConsult').value || 0);
            const p = Number(document.getElementById('billProc').value || 0);
            const m = Number(document.getElementById('billMed').value || 0);
            const o = Number(document.getElementById('billOther').value || 0);
            const d = Number(document.getElementById('billDiscount').value || 0);
            const t = Number(document.getElementById('billTax').value || 0);
            const net = Math.max(0, c + p + m + o - d + t);
            document.getElementById('billNetTotalPreview').value = UI.formatCurrency(net);
        };
        document.querySelectorAll('.bill-calc').forEach(inp => inp.addEventListener('input', recalc));

        document.getElementById('billForm').addEventListener('submit', async (e) => {
            e.preventDefault();
            const consult = Number(document.getElementById('billConsult').value || 0);
            const proc = Number(document.getElementById('billProc').value || 0);
            const med = Number(document.getElementById('billMed').value || 0);
            const other = Number(document.getElementById('billOther').value || 0);

            const items = [];
            if (consult > 0) items.push({ itemType: 'CONSULTATION', itemDescription: 'Doctor Consultation Fee', quantity: 1, unitPrice: consult });
            if (proc > 0) items.push({ itemType: 'PROCEDURE', itemDescription: 'Clinical Procedures & Diagnostics', quantity: 1, unitPrice: proc });
            if (med > 0) items.push({ itemType: 'MEDICINE', itemDescription: 'Pharmacy Medications', quantity: 1, unitPrice: med });
            if (other > 0) items.push({ itemType: 'OTHER', itemDescription: 'Hospital Service Charges', quantity: 1, unitPrice: other });

            try {
                await Api.post('/api/billing', {
                    patientId: Number(document.getElementById('billPatient').value),
                    appointmentId: preApptId,
                    billDate: document.getElementById('billDate').value,
                    consultationCharges: consult,
                    procedureCharges: proc,
                    medicineCharges: med,
                    otherCharges: other,
                    discountAmount: Number(document.getElementById('billDiscount').value || 0),
                    taxAmount: Number(document.getElementById('billTax').value || 0),
                    notes: document.getElementById('billNotes').value.trim(),
                    billItems: items
                });
                UI.toast('Invoice generated successfully');
                UI.closeModal();
                renderBilling();
            } catch (err) {
                UI.toast(err.message, 'danger');
            }
        });
    }

    function openCreateBillForAppt(apptId, patientId) {
        openCreateBillModal(apptId, patientId);
    }

    // ==================== PAYMENTS ====================
    async function renderPayments() {
        const container = document.getElementById('mainContent');
        const payments = await Api.get('/api/payments');

        container.innerHTML = `
            <div class="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
                <div>
                    <h4 class="fw-bold mb-1">Payments Ledger</h4>
                    <div class="text-muted small">Track partial/full invoice settlements, receipts, and payment methods</div>
                </div>
                <button class="btn btn-success" id="recordPayBtn">
                    <i class="bi bi-credit-card me-1"></i> Record Payment
                </button>
            </div>

            <div class="card-saas p-3">
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead>
                            <tr>
                                <th>Receipt No</th>
                                <th>Invoice No</th>
                                <th>Payment Date</th>
                                <th>Method</th>
                                <th>Transaction Ref</th>
                                <th>Amount Paid</th>
                                <th>Received By</th>
                                <th>Status</th>
                            </tr>
                        </thead>
                        <tbody>
                            ${payments.length === 0 ? `<tr><td colspan="8" class="text-center py-4 text-muted">No payments recorded yet.</td></tr>` :
                                payments.map(p => `
                                    <tr>
                                        <td><span class="fw-semibold text-success">${UI.escapeHtml(p.receiptNumber)}</span></td>
                                        <td><a href="javascript:void(0)" class="fw-semibold text-decoration-none" onclick="window.BillingModule.viewBill(${p.billId})">${UI.escapeHtml(p.billNumber)}</a></td>
                                        <td>${(p.paymentDate || '').replace('T', ' ').slice(0, 16)}</td>
                                        <td><span class="badge bg-light text-dark border">${UI.escapeHtml(p.paymentMethod)}</span></td>
                                        <td class="small text-muted">${UI.escapeHtml(p.transactionReference || '—')}</td>
                                        <td class="fw-bold text-success">${UI.formatCurrency(p.amountPaid)}</td>
                                        <td class="small">${UI.escapeHtml(p.receivedByUsername || 'System')}</td>
                                        <td>${UI.statusBadge(p.paymentStatus)}</td>
                                    </tr>
                                `).join('')
                            }
                        </tbody>
                    </table>
                </div>
            </div>
        `;

        document.getElementById('recordPayBtn').addEventListener('click', () => openRecordPaymentModal());
    }

    async function openRecordPaymentModal(preBillId = null) {
        const allBills = await Api.get('/api/billing');
        const unpaid = allBills.filter(b => Number(b.remainingBalance) > 0);

        if (!unpaid.length) {
            UI.toast('All bills are already fully paid!', 'info');
            return;
        }

        const html = `
            <form id="paymentForm">
                <div class="mb-3">
                    <label class="form-label small fw-semibold">Select Invoice *</label>
                    <select class="form-select" id="payBillId" required>
                        ${unpaid.map(b => `<option value="${b.id}" data-bal="${b.remainingBalance}" ${String(preBillId || '') === String(b.id) ? 'selected' : ''}>
                            ${UI.escapeHtml(b.billNumber)} — ${UI.escapeHtml(b.patientName)} (Balance: ${UI.formatCurrency(b.remainingBalance)})
                        </option>`).join('')}
                    </select>
                </div>
                <div class="row g-3 mb-3">
                    <div class="col-md-6">
                        <label class="form-label small fw-semibold">Amount Paid (Rs.) *</label>
                        <input type="number" step="0.01" min="1" class="form-control" id="payAmount" required>
                        <div class="form-text">Supports partial or full payment against remaining balance.</div>
                    </div>
                    <div class="col-md-6">
                        <label class="form-label small fw-semibold">Payment Method *</label>
                        <select class="form-select" id="payMethod" required>
                            <option value="CASH">Cash</option>
                            <option value="UPI">UPI</option>
                            <option value="CREDIT_CARD">Credit Card</option>
                            <option value="DEBIT_CARD">Debit Card</option>
                            <option value="NET_BANKING">Net Banking</option>
                        </select>
                    </div>
                </div>
                <div class="mb-3">
                    <label class="form-label small fw-semibold">Transaction / Reference ID</label>
                    <input type="text" class="form-control" id="payRef" placeholder="e.g., UPI-REF-12345 or Cash receipt ref">
                </div>
                <div class="d-flex justify-content-end gap-2">
                    <button type="button" class="btn btn-light" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn btn-success">Confirm Payment</button>
                </div>
            </form>
        `;

        UI.openModal('Record Patient Payment', html);

        const billSel = document.getElementById('payBillId');
        const amtInp = document.getElementById('payAmount');
        const syncBalance = () => {
            const opt = billSel.options[billSel.selectedIndex];
            if (opt) amtInp.value = Number(opt.dataset.bal || 0).toFixed(2);
        };
        syncBalance();
        billSel.addEventListener('change', syncBalance);

        document.getElementById('paymentForm').addEventListener('submit', async (e) => {
            e.preventDefault();
            try {
                await Api.post('/api/payments', {
                    billId: Number(billSel.value),
                    amountPaid: Number(amtInp.value),
                    paymentMethod: document.getElementById('payMethod').value,
                    transactionReference: document.getElementById('payRef').value.trim()
                });
                UI.toast('Payment recorded successfully');
                UI.closeModal();
                window.App.refreshCurrentPage();
            } catch (err) {
                UI.toast(err.message, 'danger');
            }
        });
    }

    return { renderBilling, viewBill, printInvoice, openCreateBillModal, openCreateBillForAppt, renderPayments, openRecordPaymentModal };
})();
