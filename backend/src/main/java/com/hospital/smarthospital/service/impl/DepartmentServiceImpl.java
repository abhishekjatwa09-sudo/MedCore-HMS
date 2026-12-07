package com.hospital.smarthospital.service.impl;

import com.hospital.smarthospital.dto.department.DepartmentDto;
import com.hospital.smarthospital.entity.Department;
import com.hospital.smarthospital.exception.BadRequestException;
import com.hospital.smarthospital.exception.ResourceNotFoundException;
import com.hospital.smarthospital.repository.DepartmentRepository;
import com.hospital.smarthospital.repository.DoctorRepository;
import com.hospital.smarthospital.service.AuditLogService;
import com.hospital.smarthospital.service.DepartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DepartmentServiceImpl implements DepartmentService {

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private AuditLogService auditLogService;

    @Override
    @Transactional(readOnly = true)
    public List<DepartmentDto> getAllDepartments() {
        return departmentRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DepartmentDto> getActiveDepartments() {
        return departmentRepository.findByActiveTrue().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public DepartmentDto getDepartmentById(Long id) {
        Department dept = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + id));
        return mapToDto(dept);
    }

    @Override
    @Transactional
    public DepartmentDto createDepartment(DepartmentDto dto, String username, String clientIp) {
        if (departmentRepository.existsByName(dto.getName())) {
            throw new BadRequestException("Department with name '" + dto.getName() + "' already exists");
        }
        if (departmentRepository.existsByCode(dto.getCode())) {
            throw new BadRequestException("Department with code '" + dto.getCode() + "' already exists");
        }

        Department dept = new Department();
        dept.setName(dto.getName());
        dept.setCode(dto.getCode().toUpperCase());
        dept.setDescription(dto.getDescription());
        dept.setHeadDoctorName(dto.getHeadDoctorName());
        dept.setLocation(dto.getLocation());
        dept.setActive(dto.isActive());

        Department saved = departmentRepository.save(dept);

        auditLogService.logAction(
                null,
                username,
                "ADMIN",
                "CREATE_DEPARTMENT",
                "DEPARTMENT",
                saved.getCode(),
                "Created department: " + saved.getName(),
                clientIp
        );

        return mapToDto(saved);
    }

    @Override
    @Transactional
    public DepartmentDto updateDepartment(Long id, DepartmentDto dto, String username, String clientIp) {
        Department dept = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + id));

        dept.setName(dto.getName());
        dept.setDescription(dto.getDescription());
        dept.setHeadDoctorName(dto.getHeadDoctorName());
        dept.setLocation(dto.getLocation());
        dept.setActive(dto.isActive());

        Department updated = departmentRepository.save(dept);

        auditLogService.logAction(
                null,
                username,
                "ADMIN",
                "UPDATE_DEPARTMENT",
                "DEPARTMENT",
                updated.getCode(),
                "Updated department: " + updated.getName(),
                clientIp
        );

        return mapToDto(updated);
    }

    @Override
    @Transactional
    public void toggleDepartmentStatus(Long id, String username, String clientIp) {
        Department dept = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + id));

        dept.setActive(!dept.isActive());
        departmentRepository.save(dept);

        auditLogService.logAction(
                null,
                username,
                "ADMIN",
                "TOGGLE_DEPARTMENT",
                "DEPARTMENT",
                dept.getCode(),
                "Changed active status to " + dept.isActive(),
                clientIp
        );
    }

    private DepartmentDto mapToDto(Department dept) {
        long count = doctorRepository.findByDepartmentId(dept.getId()).size();
        return new DepartmentDto(
                dept.getId(),
                dept.getName(),
                dept.getCode(),
                dept.getDescription(),
                dept.getHeadDoctorName(),
                dept.getLocation(),
                dept.isActive(),
                count
        );
    }
}
