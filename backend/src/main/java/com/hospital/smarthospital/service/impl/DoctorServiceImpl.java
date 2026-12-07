package com.hospital.smarthospital.service.impl;

import com.hospital.smarthospital.dto.doctor.DoctorAvailabilityDto;
import com.hospital.smarthospital.dto.doctor.DoctorRequestDto;
import com.hospital.smarthospital.dto.doctor.DoctorResponseDto;
import com.hospital.smarthospital.entity.Department;
import com.hospital.smarthospital.entity.Doctor;
import com.hospital.smarthospital.entity.DoctorAvailability;
import com.hospital.smarthospital.entity.User;
import com.hospital.smarthospital.exception.BadRequestException;
import com.hospital.smarthospital.exception.ResourceNotFoundException;
import com.hospital.smarthospital.repository.DepartmentRepository;
import com.hospital.smarthospital.repository.DoctorAvailabilityRepository;
import com.hospital.smarthospital.repository.DoctorRepository;
import com.hospital.smarthospital.repository.UserRepository;
import com.hospital.smarthospital.service.AuditLogService;
import com.hospital.smarthospital.service.DoctorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DoctorServiceImpl implements DoctorService {

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private DoctorAvailabilityRepository doctorAvailabilityRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuditLogService auditLogService;

    @Override
    @Transactional(readOnly = true)
    public List<DoctorResponseDto> getAllDoctors() {
        return doctorRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DoctorResponseDto> getActiveDoctors() {
        return doctorRepository.findByActiveTrue().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DoctorResponseDto> getDoctorsByDepartment(Long departmentId) {
        return doctorRepository.findByDepartmentIdAndActiveTrue(departmentId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public DoctorResponseDto getDoctorById(Long id) {
        Doctor doc = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + id));
        return mapToDto(doc);
    }

    @Override
    @Transactional(readOnly = true)
    public DoctorResponseDto getDoctorByUserId(Long userId) {
        Doctor doc = doctorRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor profile not found for user id: " + userId));
        return mapToDto(doc);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DoctorResponseDto> searchDoctors(String query) {
        return doctorRepository.searchDoctors(query).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public DoctorResponseDto createDoctor(DoctorRequestDto dto, String username, String clientIp) {
        Department dept = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + dto.getDepartmentId()));

        if (doctorRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new BadRequestException("Doctor with email '" + dto.getEmail() + "' already exists");
        }

        String doctorCode = dto.getDoctorCode();
        if (doctorCode == null || doctorCode.isBlank()) {
            long count = doctorRepository.count() + 1;
            doctorCode = String.format("DOC-%04d", 1000 + count);
        }

        Doctor doc = new Doctor();
        doc.setDoctorCode(doctorCode);
        doc.setFullName(dto.getFullName());
        doc.setEmail(dto.getEmail());
        doc.setPhone(dto.getPhone());
        doc.setDepartment(dept);
        doc.setSpecialization(dto.getSpecialization());
        doc.setQualification(dto.getQualification());
        doc.setExperienceYears(dto.getExperienceYears());
        doc.setConsultationFee(dto.getConsultationFee());
        doc.setRoomNumber(dto.getRoomNumber());
        doc.setAvailableDays(dto.getAvailableDays());
        doc.setActive(dto.isActive());

        if (dto.getUserId() != null) {
            User user = userRepository.findById(dto.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + dto.getUserId()));
            doc.setUser(user);
        }

        Doctor saved = doctorRepository.save(doc);

        auditLogService.logAction(
                null,
                username,
                "ADMIN",
                "CREATE_DOCTOR",
                "DOCTOR",
                saved.getDoctorCode(),
                "Registered doctor: " + saved.getFullName() + " (" + dept.getName() + ")",
                clientIp
        );

        return mapToDto(saved);
    }

    @Override
    @Transactional
    public DoctorResponseDto updateDoctor(Long id, DoctorRequestDto dto, String username, String clientIp) {
        Doctor doc = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + id));

        Department dept = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + dto.getDepartmentId()));

        doc.setFullName(dto.getFullName());
        doc.setEmail(dto.getEmail());
        doc.setPhone(dto.getPhone());
        doc.setDepartment(dept);
        doc.setSpecialization(dto.getSpecialization());
        doc.setQualification(dto.getQualification());
        doc.setExperienceYears(dto.getExperienceYears());
        doc.setConsultationFee(dto.getConsultationFee());
        doc.setRoomNumber(dto.getRoomNumber());
        doc.setAvailableDays(dto.getAvailableDays());
        doc.setActive(dto.isActive());

        if (dto.getUserId() != null) {
            User user = userRepository.findById(dto.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + dto.getUserId()));
            doc.setUser(user);
        }

        Doctor updated = doctorRepository.save(doc);

        auditLogService.logAction(
                null,
                username,
                "ADMIN",
                "UPDATE_DOCTOR",
                "DOCTOR",
                updated.getDoctorCode(),
                "Updated doctor profile: " + updated.getFullName(),
                clientIp
        );

        return mapToDto(updated);
    }

    @Override
    @Transactional
    public void toggleDoctorStatus(Long id, String username, String clientIp) {
        Doctor doc = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + id));

        doc.setActive(!doc.isActive());
        doctorRepository.save(doc);

        auditLogService.logAction(
                null,
                username,
                "ADMIN",
                "TOGGLE_DOCTOR",
                "DOCTOR",
                doc.getDoctorCode(),
                "Changed doctor active state to " + doc.isActive(),
                clientIp
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<DoctorAvailabilityDto> getDoctorAvailabilities(Long doctorId) {
        return doctorAvailabilityRepository.findByDoctorIdAndActiveTrue(doctorId).stream()
                .map(this::mapAvailabilityToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public DoctorAvailabilityDto addDoctorAvailability(Long doctorId, DoctorAvailabilityDto dto, String username, String clientIp) {
        Doctor doc = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + doctorId));

        DoctorAvailability da = new DoctorAvailability();
        da.setDoctor(doc);
        da.setDayOfWeek(dto.getDayOfWeek().toUpperCase());
        da.setStartTime(dto.getStartTime());
        da.setEndTime(dto.getEndTime());
        da.setSlotDurationMinutes(dto.getSlotDurationMinutes() > 0 ? dto.getSlotDurationMinutes() : 30);
        da.setActive(true);

        DoctorAvailability saved = doctorAvailabilityRepository.save(da);

        auditLogService.logAction(
                null,
                username,
                "ADMIN",
                "ADD_DOCTOR_AVAILABILITY",
                "DOCTOR",
                doc.getDoctorCode(),
                "Added schedule for " + da.getDayOfWeek() + ": " + da.getStartTime() + " - " + da.getEndTime(),
                clientIp
        );

        return mapAvailabilityToDto(saved);
    }

    @Override
    @Transactional
    public void deleteDoctorAvailability(Long availabilityId, String username, String clientIp) {
        DoctorAvailability da = doctorAvailabilityRepository.findById(availabilityId)
                .orElseThrow(() -> new ResourceNotFoundException("Availability slot not found: " + availabilityId));

        doctorAvailabilityRepository.delete(da);

        auditLogService.logAction(
                null,
                username,
                "ADMIN",
                "DELETE_DOCTOR_AVAILABILITY",
                "DOCTOR",
                da.getDoctor().getDoctorCode(),
                "Deleted schedule slot for " + da.getDayOfWeek(),
                clientIp
        );
    }

    private DoctorResponseDto mapToDto(Doctor doc) {
        DoctorResponseDto dto = new DoctorResponseDto();
        dto.setId(doc.getId());
        dto.setDoctorCode(doc.getDoctorCode());
        dto.setFullName(doc.getFullName());
        dto.setEmail(doc.getEmail());
        dto.setPhone(doc.getPhone());
        dto.setDepartmentId(doc.getDepartment().getId());
        dto.setDepartmentName(doc.getDepartment().getName());
        dto.setSpecialization(doc.getSpecialization());
        dto.setQualification(doc.getQualification());
        dto.setExperienceYears(doc.getExperienceYears());
        dto.setConsultationFee(doc.getConsultationFee());
        dto.setRoomNumber(doc.getRoomNumber());
        dto.setAvailableDays(doc.getAvailableDays());
        dto.setActive(doc.isActive());
        if (doc.getUser() != null) {
            dto.setUserId(doc.getUser().getId());
        }
        dto.setAvailabilityList(getDoctorAvailabilities(doc.getId()));
        return dto;
    }

    private DoctorAvailabilityDto mapAvailabilityToDto(DoctorAvailability da) {
        return new DoctorAvailabilityDto(
                da.getId(),
                da.getDoctor().getId(),
                da.getDayOfWeek(),
                da.getStartTime(),
                da.getEndTime(),
                da.getSlotDurationMinutes(),
                da.isActive()
        );
    }
}
