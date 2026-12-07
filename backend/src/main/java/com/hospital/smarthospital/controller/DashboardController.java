package com.hospital.smarthospital.controller;

import com.hospital.smarthospital.dto.common.ApiResponse;
import com.hospital.smarthospital.dto.dashboard.ChartDataDto;
import com.hospital.smarthospital.dto.dashboard.DashboardStatsDto;
import com.hospital.smarthospital.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<DashboardStatsDto>> getStats() {
        return ResponseEntity.ok(ApiResponse.success("Dashboard metrics loaded", dashboardService.getDashboardStats()));
    }

    @GetMapping("/charts")
    public ResponseEntity<ApiResponse<ChartDataDto>> getCharts() {
        return ResponseEntity.ok(ApiResponse.success("Dashboard chart analytics loaded", dashboardService.getDashboardCharts()));
    }
}
