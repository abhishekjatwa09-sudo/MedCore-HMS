// Centralized API Client & UI Utilities for MedCore HMS

const API_BASE = window.location.protocol === 'file:' ? 'http://localhost:8080' : '';

const AuthStore = {
    getToken: () => localStorage.getItem('hms_token'),
    setSession: (data) => {
        localStorage.setItem('hms_token', data.token);
        localStorage.setItem('hms_user', JSON.stringify({
            id: data.id,
            username: data.username,
            email: data.email,
            fullName: data.fullName,
            role: data.role
        }));
    },
    getUser: () => {
        try {
            return JSON.parse(localStorage.getItem('hms_user') || 'null');
        } catch {
            return null;
        }
    },
    clear: () => {
        localStorage.removeItem('hms_token');
        localStorage.removeItem('hms_user');
    },
    hasRole: (...roles) => {
        const user = AuthStore.getUser();
        return user && roles.includes(user.role);
    }
};

const Api = {
    async request(path, options = {}) {
        const token = AuthStore.getToken();
        const headers = {
            'Content-Type': 'application/json',
            ...(options.headers || {})
        };
        if (token) {
            headers['Authorization'] = `Bearer ${token}`;
        }

        const showLoader = options.loader !== false;
        if (showLoader) UI.loading(true);

        try {
            const res = await fetch(`${API_BASE}${path}`, {
                ...options,
                headers
            });

            if (res.status === 401 && !path.includes('/api/auth/login')) {
                AuthStore.clear();
                UI.toast('Session expired. Please sign in again.', 'warning');
                if (window.App) window.App.showLogin();
                throw new Error('Unauthorized');
            }

            const contentType = res.headers.get('content-type') || '';
            let body;
            if (contentType.includes('application/json')) {
                body = await res.json();
            } else {
                const txt = await res.text();
                body = { success: res.ok, message: txt || res.statusText, data: null };
            }

            if (!res.ok || body.success === false) {
                let errMsg = body.message || `Request failed (${res.status})`;
                if (body.data && typeof body.data === 'object' && !Array.isArray(body.data)) {
                    const values = Object.values(body.data);
                    if (values.length > 0 && !values.includes(errMsg)) {
                        const details = Object.entries(body.data).map(([k, v]) => `${k}: ${v}`).join('; ');
                        if (details) errMsg += ` — ${details}`;
                    }
                }
                const err = new Error(errMsg);
                err.status = res.status;
                err.fieldErrors = body.data;
                throw err;
            }

            return body.data !== undefined ? body.data : body;
        } finally {
            if (showLoader) UI.loading(false);
        }
    },

    get: (path, opts = {}) => Api.request(path, { method: 'GET', ...opts }),
    post: (path, data, opts = {}) => Api.request(path, { method: 'POST', body: JSON.stringify(data), ...opts }),
    put: (path, data = null, opts = {}) => Api.request(path, { method: 'PUT', body: data !== null ? JSON.stringify(data) : undefined, ...opts }),
    del: (path, opts = {}) => Api.request(path, { method: 'DELETE', ...opts }),

    async downloadCsv(path, filename) {
        const token = AuthStore.getToken();
        UI.loading(true);
        try {
            const res = await fetch(`${API_BASE}${path}`, {
                headers: token ? { 'Authorization': `Bearer ${token}` } : {}
            });
            if (!res.ok) throw new Error('Failed to export CSV');
            const blob = await res.blob();
            const url = window.URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = url;
            a.download = filename;
            document.body.appendChild(a);
            a.click();
            a.remove();
            window.URL.revokeObjectURL(url);
            UI.toast(`Downloaded ${filename}`, 'success');
        } catch (err) {
            UI.toast(err.message, 'danger');
        } finally {
            UI.loading(false);
        }
    }
};

const UI = {
    modalInstance: null,
    confirmInstance: null,

    loading(show) {
        const el = document.getElementById('loadingOverlay');
        if (el) el.classList.toggle('d-none', !show);
    },

    toast(message, type = 'success') {
        const container = document.getElementById('toastContainer');
        if (!container) return;
        const iconMap = {
            success: 'bi-check-circle-fill',
            danger: 'bi-exclamation-triangle-fill',
            warning: 'bi-exclamation-circle-fill',
            info: 'bi-info-circle-fill'
        };
        const id = 'toast_' + Date.now() + Math.random().toString(36).slice(2, 6);
        const html = `
            <div id="${id}" class="toast align-items-center text-bg-${type} border-0 shadow-lg" role="alert">
                <div class="d-flex">
                    <div class="toast-body d-flex align-items-center gap-2">
                        <i class="bi ${iconMap[type] || 'bi-info-circle-fill'}"></i>
                        <span>${UI.escapeHtml(message)}</span>
                    </div>
                    <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast"></button>
                </div>
            </div>
        `;
        container.insertAdjacentHTML('beforeend', html);
        const toastEl = document.getElementById(id);
        const toast = new bootstrap.Toast(toastEl, { delay: 3800 });
        toast.show();
        toastEl.addEventListener('hidden.bs.toast', () => toastEl.remove());
    },

    openModal(title, bodyHtml, footerHtml = '') {
        document.getElementById('appModalTitle').textContent = title;
        document.getElementById('appModalBody').innerHTML = bodyHtml;
        const footerEl = document.getElementById('appModalFooter');
        if (footerHtml) {
            footerEl.innerHTML = footerHtml;
            footerEl.classList.remove('d-none');
        } else {
            footerEl.innerHTML = '';
            footerEl.classList.add('d-none');
        }
        const el = document.getElementById('appModal');
        UI.modalInstance = bootstrap.Modal.getOrCreateInstance(el);
        UI.modalInstance.show();
    },

    closeModal() {
        if (UI.modalInstance) UI.modalInstance.hide();
    },

    confirm(title, message, onConfirm) {
        document.getElementById('confirmModalTitle').textContent = title;
        document.getElementById('confirmModalMessage').textContent = message;
        const yesBtn = document.getElementById('confirmModalYesBtn');
        const newBtn = yesBtn.cloneNode(true);
        yesBtn.parentNode.replaceChild(newBtn, yesBtn);

        const el = document.getElementById('confirmModal');
        UI.confirmInstance = bootstrap.Modal.getOrCreateInstance(el);

        newBtn.addEventListener('click', async () => {
            UI.confirmInstance.hide();
            await onConfirm();
        });
        UI.confirmInstance.show();
    },

    escapeHtml(str) {
        if (str === null || str === undefined) return '';
        return String(str)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#39;');
    },

    formatCurrency(val) {
        const num = Number(val || 0);
        return 'Rs. ' + num.toLocaleString('en-IN', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
    },

    statusBadge(status) {
        const s = String(status || '').toUpperCase();
        let cls = 'badge-pending';
        if (['CONFIRMED'].includes(s)) cls = 'badge-confirmed';
        else if (['COMPLETED', 'PAID', 'APPROVED', 'ACTIVE', 'SUCCESS', 'TRUE'].includes(s)) cls = 'badge-completed';
        else if (['CANCELLED', 'REJECTED', 'INACTIVE', 'FALSE'].includes(s)) cls = 'badge-cancelled';
        else if (['PARTIALLY_PAID'].includes(s)) cls = 'badge-partial';
        return `<span class="status-badge ${cls}">${UI.escapeHtml(s.replace(/_/g, ' '))}</span>`;
    },

    printHtml(html) {
        const printContainer = document.getElementById('printContainer');
        printContainer.innerHTML = html;
        window.print();
    }
};
