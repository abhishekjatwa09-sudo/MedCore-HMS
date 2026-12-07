package com.hospital.smarthospital.controller;

import com.hospital.smarthospital.dto.common.ApiResponse;
import com.hospital.smarthospital.entity.AuditLog;
import com.hospital.smarthospital.service.AuditLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/audit-logs")
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class AuditLogController {

    @Autowired
    private AuditLogService auditLogService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<AuditLog>>> getAllAuditLogs() {
        return ResponseEntity.ok(ApiResponse.success("Audit logs retrieved", auditLogService.getAllAuditLogs()));
    }

    @GetMapping("/module/{module}")
    public ResponseEntity<ApiResponse<List<AuditLog>>> getLogsByModule(@PathVariable String module) {
        return ResponseEntity.ok(ApiResponse.success("Module audit logs retrieved", auditLogService.getLogsByModule(module)));
    }

    @GetMapping("/user/{username}")
    public ResponseEntity<ApiResponse<List<AuditLog>>> getLogsByUsername(@PathVariable String username) {
        return ResponseEntity.ok(ApiResponse.success("User audit logs retrieved", auditLogService.getLogsByUsername(username)));
    }
}
