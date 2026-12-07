package com.hospital.smarthospital.service;

import com.hospital.smarthospital.dto.department.DepartmentDto;

import java.util.List;

public interface DepartmentService {
    List<DepartmentDto> getAllDepartments();
    List<DepartmentDto> getActiveDepartments();
    DepartmentDto getDepartmentById(Long id);
    DepartmentDto createDepartment(DepartmentDto dto, String username, String clientIp);
    DepartmentDto updateDepartment(Long id, DepartmentDto dto, String username, String clientIp);
    void toggleDepartmentStatus(Long id, String username, String clientIp);
}
