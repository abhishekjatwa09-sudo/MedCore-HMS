package com.hospital.smarthospital.service.impl;

import com.hospital.smarthospital.entity.AuditLog;
import com.hospital.smarthospital.repository.AuditLogRepository;
import com.hospital.smarthospital.service.AuditLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuditLogServiceImpl implements AuditLogService {

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Override
    @Transactional
    public void logAction(Long userId, String username, String role, String action, String module, String recordReference, String details, String ipAddress) {
        AuditLog log = new AuditLog(userId, username, role, action, module, recordReference, details, ipAddress);
        auditLogRepository.save(log);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditLog> getAllAuditLogs() {
        return auditLogRepository.findTop100ByOrderByTimestampDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditLog> getLogsByModule(String module) {
        return auditLogRepository.findByModuleOrderByTimestampDesc(module);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditLog> getLogsByUsername(String username) {
        return auditLogRepository.findByUsernameOrderByTimestampDesc(username);
    }
}
