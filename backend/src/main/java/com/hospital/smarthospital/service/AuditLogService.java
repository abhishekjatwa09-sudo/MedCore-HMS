package com.hospital.smarthospital.service;

import com.hospital.smarthospital.entity.AuditLog;
import java.util.List;

public interface AuditLogService {
    void logAction(Long userId, String username, String role, String action, String module, String recordReference, String details, String ipAddress);
    List<AuditLog> getAllAuditLogs();
    List<AuditLog> getLogsByModule(String module);
    List<AuditLog> getLogsByUsername(String username);
}
