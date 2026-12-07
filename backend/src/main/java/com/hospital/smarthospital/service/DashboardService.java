package com.hospital.smarthospital.service;

import com.hospital.smarthospital.dto.dashboard.ChartDataDto;
import com.hospital.smarthospital.dto.dashboard.DashboardStatsDto;

public interface DashboardService {
    DashboardStatsDto getDashboardStats();
    ChartDataDto getDashboardCharts();
}
