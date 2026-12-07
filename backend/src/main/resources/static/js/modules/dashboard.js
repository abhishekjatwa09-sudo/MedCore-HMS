// Dashboard & Analytics Module
window.DashboardModule = (() => {
    const chartInstances = {};

    function destroyCharts() {
        Object.values(chartInstances).forEach(c => {
            if (c) c.destroy();
        });
    }

    async function render() {
        const container = document.getElementById('mainContent');
        destroyCharts();

        try {
            const [stats, charts] = await Promise.all([
                Api.get('/api/dashboard/stats'),
                Api.get('/api/dashboard/charts')
            ]);

            const user = AuthStore.getUser();
            container.innerHTML = `
                <div class="d-flex flex-wrap justify-content-between align-items-center mb-4 gap-2">
                    <div>
                        <h4 class="fw-bold mb-1">Welcome back, ${UI.escapeHtml(user?.fullName || 'User')}</h4>
                        <div class="text-muted small">Real-time MySQL Hospital Analytics &amp; Operations Overview</div>
                    </div>
                    <div class="d-flex gap-2">
                        <button class="btn btn-outline-primary btn-sm" id="loadAiInsightsBtn">
                            <i class="bi bi-stars me-1"></i> Generate AI Operational Insights
                        </button>
                        <button class="btn btn-primary btn-sm" onclick="window.App.navigate('appointments')">
                            <i class="bi bi-plus-circle me-1"></i> Book Appointment
                        </button>
                    </div>
                </div>

                <!-- KPI Cards Row 1 -->
                <div class="row g-3 mb-3">
                    <div class="col-6 col-md-4 col-xl-2-4">
                        <div class="stat-card h-100">
                            <div class="d-flex justify-content-between align-items-start">
                                <div>
                                    <div class="text-muted small fw-semibold">Total Patients</div>
                                    <h3 class="fw-bold mt-1 mb-0">${stats.totalPatients}</h3>
                                </div>
                                <div class="stat-icon bg-primary bg-opacity-10 text-primary"><i class="bi bi-people-fill"></i></div>
                            </div>
                        </div>
                    </div>
                    <div class="col-6 col-md-4 col-xl">
                        <div class="stat-card h-100">
                            <div class="d-flex justify-content-between align-items-start">
                                <div>
                                    <div class="text-muted small fw-semibold">Doctors</div>
                                    <h3 class="fw-bold mt-1 mb-0">${stats.totalDoctors}</h3>
                                </div>
                                <div class="stat-icon bg-info bg-opacity-10 text-info"><i class="bi bi-person-hearts"></i></div>
                            </div>
                        </div>
                    </div>
                    <div class="col-6 col-md-4 col-xl">
                        <div class="stat-card h-100">
                            <div class="d-flex justify-content-between align-items-start">
                                <div>
                                    <div class="text-muted small fw-semibold">Departments</div>
                                    <h3 class="fw-bold mt-1 mb-0">${stats.totalDepartments}</h3>
                                </div>
                                <div class="stat-icon bg-secondary bg-opacity-10 text-secondary"><i class="bi bi-building"></i></div>
                            </div>
                        </div>
                    </div>
                    <div class="col-6 col-md-6 col-xl">
                        <div class="stat-card h-100">
                            <div class="d-flex justify-content-between align-items-start">
                                <div>
                                    <div class="text-muted small fw-semibold">Total Revenue</div>
                                    <h4 class="fw-bold mt-1 mb-0 text-success">${UI.formatCurrency(stats.totalRevenue)}</h4>
                                </div>
                                <div class="stat-icon bg-success bg-opacity-10 text-success"><i class="bi bi-currency-rupee"></i></div>
                            </div>
                        </div>
                    </div>
                    <div class="col-12 col-md-6 col-xl">
                        <div class="stat-card h-100">
                            <div class="d-flex justify-content-between align-items-start">
                                <div>
                                    <div class="text-muted small fw-semibold">Pending Payments</div>
                                    <h4 class="fw-bold mt-1 mb-0 text-danger">${UI.formatCurrency(stats.pendingPayments)}</h4>
                                </div>
                                <div class="stat-icon bg-danger bg-opacity-10 text-danger"><i class="bi bi-exclamation-circle"></i></div>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- KPI Cards Row 2 -->
                <div class="row g-3 mb-4">
                    <div class="col-6 col-md-4 col-lg">
                        <div class="stat-card h-100">
                            <div class="text-muted small fw-semibold">Total Appointments</div>
                            <h4 class="fw-bold mt-1 mb-0">${stats.totalAppointments}</h4>
                        </div>
                    </div>
                    <div class="col-6 col-md-4 col-lg">
                        <div class="stat-card h-100">
                            <div class="text-muted small fw-semibold">Today's Appointments</div>
                            <h4 class="fw-bold mt-1 mb-0 text-primary">${stats.todayAppointments}</h4>
                        </div>
                    </div>
                    <div class="col-6 col-md-4 col-lg">
                        <div class="stat-card h-100">
                            <div class="text-muted small fw-semibold">Completed</div>
                            <h4 class="fw-bold mt-1 mb-0 text-success">${stats.completedAppointments}</h4>
                        </div>
                    </div>
                    <div class="col-6 col-md-6 col-lg">
                        <div class="stat-card h-100">
                            <div class="text-muted small fw-semibold">Pending Appointments</div>
                            <h4 class="fw-bold mt-1 mb-0 text-warning">${stats.pendingAppointments}</h4>
                        </div>
                    </div>
                    <div class="col-12 col-md-6 col-lg">
                        <div class="stat-card h-100">
                            <div class="text-muted small fw-semibold">Total Bills Generated</div>
                            <h4 class="fw-bold mt-1 mb-0">${stats.totalBills}</h4>
                        </div>
                    </div>
                </div>

                <!-- AI Insights Panel -->
                <div id="aiInsightsContainer" class="mb-4 d-none"></div>

                <!-- Charts Grid (6 Charts) -->
                <div class="row g-3">
                    <div class="col-12 col-lg-6">
                        <div class="card-saas p-3 h-100">
                            <h6 class="fw-bold mb-3"><i class="bi bi-graph-up-arrow text-primary me-2"></i>Monthly Appointments</h6>
                            <div style="height: 250px;"><canvas id="chartMonthlyAppointments"></canvas></div>
                        </div>
                    </div>
                    <div class="col-12 col-lg-6">
                        <div class="card-saas p-3 h-100">
                            <h6 class="fw-bold mb-3"><i class="bi bi-cash-stack text-success me-2"></i>Monthly Revenue (Rs.)</h6>
                            <div style="height: 250px;"><canvas id="chartMonthlyRevenue"></canvas></div>
                        </div>
                    </div>
                    <div class="col-12 col-lg-6">
                        <div class="card-saas p-3 h-100">
                            <h6 class="fw-bold mb-3"><i class="bi bi-building text-info me-2"></i>Department-wise Appointments</h6>
                            <div style="height: 250px;"><canvas id="chartDeptAppointments"></canvas></div>
                        </div>
                    </div>
                    <div class="col-12 col-lg-6">
                        <div class="card-saas p-3 h-100">
                            <h6 class="fw-bold mb-3"><i class="bi bi-person-badge text-warning me-2"></i>Doctor-wise Appointments</h6>
                            <div style="height: 250px;"><canvas id="chartDoctorAppointments"></canvas></div>
                        </div>
                    </div>
                    <div class="col-12 col-lg-6">
                        <div class="card-saas p-3 h-100">
                            <h6 class="fw-bold mb-3"><i class="bi bi-person-plus text-primary me-2"></i>Monthly Patient Registrations</h6>
                            <div style="height: 250px;"><canvas id="chartMonthlyRegistrations"></canvas></div>
                        </div>
                    </div>
                    <div class="col-12 col-lg-6">
                        <div class="card-saas p-3 h-100">
                            <h6 class="fw-bold mb-3"><i class="bi bi-pie-chart text-success me-2"></i>Payment Status Distribution</h6>
                            <div style="height: 250px;"><canvas id="chartPaymentStatus"></canvas></div>
                        </div>
                    </div>
                </div>
            `;

            initCharts(charts);

            document.getElementById('loadAiInsightsBtn').addEventListener('click', loadAiInsights);
        } catch (err) {
            container.innerHTML = `<div class="alert alert-danger">Failed to load dashboard: ${UI.escapeHtml(err.message)}</div>`;
        }
    }

    async function loadAiInsights() {
        const box = document.getElementById('aiInsightsContainer');
        try {
            const data = await Api.get('/api/ai/hospital-insights');
            box.classList.remove('d-none');
            box.innerHTML = `
                <div class="card-saas p-4 border-primary border-opacity-50" style="background: linear-gradient(135deg, #f0f9ff 0%, #ffffff 100%);">
                    <div class="d-flex justify-content-between align-items-center mb-2">
                        <h6 class="fw-bold text-primary mb-0"><i class="bi bi-stars me-2"></i>AI Hospital Analytics &amp; Operational Insights</h6>
                        <span class="badge bg-primary bg-opacity-10 text-primary">${UI.escapeHtml(data.engineSource)}</span>
                    </div>
                    <p class="mb-3 text-dark">${UI.escapeHtml(data.overview)}</p>
                    <div class="row g-3">
                        <div class="col-md-4">
                            <div class="fw-semibold small text-muted mb-1">Appointment &amp; Revenue Trends</div>
                            <ul class="small mb-0 ps-3">${(data.trends || []).map(t => `<li>${UI.escapeHtml(t)}</li>`).join('')}</ul>
                        </div>
                        <div class="col-md-4">
                            <div class="fw-semibold small text-muted mb-1">Department Workload</div>
                            <ul class="small mb-0 ps-3">${(data.departmentWorkloadInsights || []).map(t => `<li>${UI.escapeHtml(t)}</li>`).join('')}</ul>
                        </div>
                        <div class="col-md-4">
                            <div class="fw-semibold small text-muted mb-1">Management Recommendations</div>
                            <ul class="small mb-0 ps-3">${(data.managementRecommendations || []).map(t => `<li>${UI.escapeHtml(t)}</li>`).join('')}</ul>
                        </div>
                    </div>
                </div>
            `;
        } catch (err) {
            UI.toast('Could not generate AI insights: ' + err.message, 'danger');
        }
    }

    function initCharts(charts) {
        const palette = ['#0284c7', '#10b981', '#f59e0b', '#8b5cf6', '#ef4444', '#06b6d4', '#ec4899'];

        chartInstances.monthlyAppt = new Chart(document.getElementById('chartMonthlyAppointments'), {
            type: 'line',
            data: {
                labels: charts.monthlyAppointmentsLabels || [],
                datasets: [{
                    label: 'Appointments',
                    data: charts.monthlyAppointmentsData || [],
                    borderColor: '#0284c7',
                    backgroundColor: 'rgba(2, 132, 199, 0.12)',
                    fill: true,
                    tension: 0.35
                }]
            },
            options: { responsive: true, maintainAspectRatio: false, plugins: { legend: { display: false } } }
        });

        chartInstances.monthlyRev = new Chart(document.getElementById('chartMonthlyRevenue'), {
            type: 'bar',
            data: {
                labels: charts.monthlyRevenueLabels || [],
                datasets: [{
                    label: 'Revenue (Rs.)',
                    data: charts.monthlyRevenueData || [],
                    backgroundColor: '#10b981',
                    borderRadius: 6
                }]
            },
            options: { responsive: true, maintainAspectRatio: false, plugins: { legend: { display: false } } }
        });

        chartInstances.deptAppt = new Chart(document.getElementById('chartDeptAppointments'), {
            type: 'bar',
            data: {
                labels: charts.departmentAppointmentsLabels || [],
                datasets: [{
                    label: 'Appointments',
                    data: charts.departmentAppointmentsData || [],
                    backgroundColor: palette,
                    borderRadius: 6
                }]
            },
            options: { responsive: true, maintainAspectRatio: false, plugins: { legend: { display: false } } }
        });

        chartInstances.docAppt = new Chart(document.getElementById('chartDoctorAppointments'), {
            type: 'bar',
            data: {
                labels: charts.doctorAppointmentsLabels || [],
                datasets: [{
                    label: 'Appointments',
                    data: charts.doctorAppointmentsData || [],
                    backgroundColor: '#6366f1',
                    borderRadius: 6
                }]
            },
            options: { indexAxis: 'y', responsive: true, maintainAspectRatio: false, plugins: { legend: { display: false } } }
        });

        chartInstances.monthlyReg = new Chart(document.getElementById('chartMonthlyRegistrations'), {
            type: 'line',
            data: {
                labels: charts.monthlyRegistrationsLabels || [],
                datasets: [{
                    label: 'Registrations',
                    data: charts.monthlyRegistrationsData || [],
                    borderColor: '#0ea5e9',
                    backgroundColor: 'rgba(14, 165, 233, 0.12)',
                    fill: true,
                    tension: 0.35
                }]
            },
            options: { responsive: true, maintainAspectRatio: false, plugins: { legend: { display: false } } }
        });

        chartInstances.paymentStatus = new Chart(document.getElementById('chartPaymentStatus'), {
            type: 'doughnut',
            data: {
                labels: charts.paymentStatusLabels || [],
                datasets: [{
                    data: charts.paymentStatusData || [],
                    backgroundColor: ['#10b981', '#f59e0b', '#ef4444']
                }]
            },
            options: { responsive: true, maintainAspectRatio: false }
        });
    }

    return { render };
})();
