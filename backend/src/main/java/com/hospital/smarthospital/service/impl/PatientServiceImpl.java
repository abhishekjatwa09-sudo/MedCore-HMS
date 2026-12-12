package com.hospital.smarthospital.service.impl;

import com.hospital.smarthospital.dto.patient.PatientProfileDto;
import com.hospital.smarthospital.dto.patient.PatientRequestDto;
import com.hospital.smarthospital.dto.patient.PatientResponseDto;
import com.hospital.smarthospital.entity.Bill;
import com.hospital.smarthospital.entity.Patient;
import com.hospital.smarthospital.exception.BadRequestException;
import com.hospital.smarthospital.exception.ResourceNotFoundException;
import com.hospital.smarthospital.repository.*;
import com.hospital.smarthospital.service.AuditLogService;
import com.hospital.smarthospital.service.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PatientServiceImpl implements PatientService {

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private MedicalRecordRepository medicalRecordRepository;

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    @Autowired
    private BillRepository billRepository;

    @Autowired
    private AuditLogService auditLogService;

    @Override
    @Transactional(readOnly = true)
    public List<PatientResponseDto> getAllPatients() {
        return patientRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PatientResponseDto getPatientById(Long id) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + id));
        return mapToDto(patient);
    }

    @Override
    @Transactional(readOnly = true)
    public PatientResponseDto getPatientByRegNo(String regNo) {
        Patient patient = patientRepository.findByPatientRegNo(regNo)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with registration number: " + regNo));
        return mapToDto(patient);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PatientResponseDto> searchPatients(String query) {
        return patientRepository.searchPatients(query).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public PatientResponseDto createPatient(PatientRequestDto dto, String username, String clientIp) {
        String phone = dto.getPhone();
        validateMobileNumber(phone);

        if (patientRepository.existsByPhone(phone)) {
            throw new BadRequestException("This mobile number is already registered.");
        }

        String regNo = dto.getPatientRegNo();
        if (regNo == null || regNo.isBlank()) {
            int year = LocalDate.now().getYear();
            long count = patientRepository.count() + 1;
            regNo = String.format("PAT-%d-%03d", year, count);
        } else if (patientRepository.existsByPatientRegNo(regNo)) {
            throw new BadRequestException("Patient registration number '" + regNo + "' already exists");
        }

        Patient patient = new Patient();
        patient.setPatientRegNo(regNo);
        patient.setFullName(dto.getFullName());
        patient.setDateOfBirth(dto.getDateOfBirth());
        patient.setGender(dto.getGender().toUpperCase());
        patient.setBloodGroup(dto.getBloodGroup());
        patient.setPhone(phone);
        patient.setEmail(dto.getEmail());
        patient.setAddress(dto.getAddress());
        patient.setEmergencyContactName(dto.getEmergencyContactName());
        patient.setEmergencyContactPhone(dto.getEmergencyContactPhone());
        patient.setAllergies(dto.getAllergies());
        patient.setMedicalHistory(dto.getMedicalHistory());

        Patient saved = patientRepository.saveAndFlush(patient);

        auditLogService.logAction(
                null,
                username,
                "USER",
                "CREATE_PATIENT",
                "PATIENT",
                saved.getPatientRegNo(),
                "Registered new patient: " + saved.getFullName(),
                clientIp
        );

        return mapToDto(saved);
    }

    @Override
    @Transactional
    public PatientResponseDto updatePatient(Long id, PatientRequestDto dto, String username, String clientIp) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + id));

        String phone = dto.getPhone();
        validateMobileNumber(phone);

        if (patientRepository.existsByPhoneAndIdNot(phone, id)) {
            throw new BadRequestException("This mobile number is already registered.");
        }

        patient.setFullName(dto.getFullName());
        patient.setDateOfBirth(dto.getDateOfBirth());
        patient.setGender(dto.getGender().toUpperCase());
        patient.setBloodGroup(dto.getBloodGroup());
        patient.setPhone(phone);
        patient.setEmail(dto.getEmail());
        patient.setAddress(dto.getAddress());
        patient.setEmergencyContactName(dto.getEmergencyContactName());
        patient.setEmergencyContactPhone(dto.getEmergencyContactPhone());
        patient.setAllergies(dto.getAllergies());
        patient.setMedicalHistory(dto.getMedicalHistory());

        Patient updated = patientRepository.saveAndFlush(patient);

        auditLogService.logAction(
                null,
                username,
                "USER",
                "UPDATE_PATIENT",
                "PATIENT",
                updated.getPatientRegNo(),
                "Updated patient record: " + updated.getFullName(),
                clientIp
        );

        return mapToDto(updated);
    }

    @Override
    @Transactional
    public void deletePatient(Long id, String username, String clientIp) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + id));

        String regNo = patient.getPatientRegNo();
        String name = patient.getFullName();

        patientRepository.delete(patient);

        auditLogService.logAction(
                null,
                username,
                "ADMIN",
                "DELETE_PATIENT",
                "PATIENT",
                regNo,
                "Deleted patient: " + name,
                clientIp
        );
    }

    @Override
    @Transactional(readOnly = true)
    public PatientProfileDto getPatientProfile(Long id) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + id));

        PatientProfileDto profile = new PatientProfileDto();
        profile.setPatient(mapToDto(patient));

        var appointments = appointmentRepository.findByPatientIdOrderByAppointmentDateDescAppointmentTimeDesc(id);
        var medicalRecords = medicalRecordRepository.findByPatientIdOrderByVisitDateDesc(id);
        var prescriptions = prescriptionRepository.findByPatientIdOrderByPrescriptionDateDesc(id);
        var bills = billRepository.findByPatientIdOrderByBillDateDesc(id);

        profile.setTotalAppointments(appointments.size());
        profile.setTotalMedicalRecords(medicalRecords.size());
        profile.setTotalPrescriptions(prescriptions.size());

        BigDecimal totalBilled = BigDecimal.ZERO;
        BigDecimal totalPaid = BigDecimal.ZERO;
        BigDecimal totalBalance = BigDecimal.ZERO;

        for (Bill b : bills) {
            if (b.getTotalAmount() != null) totalBilled = totalBilled.add(b.getTotalAmount());
            if (b.getPaidAmount() != null) totalPaid = totalPaid.add(b.getPaidAmount());
            if (b.getRemainingBalance() != null) totalBalance = totalBalance.add(b.getRemainingBalance());
        }

        profile.setTotalBilled(totalBilled);
        profile.setTotalPaid(totalPaid);
        profile.setOutstandingBalance(totalBalance);

        profile.setAppointments(appointments);
        profile.setMedicalRecords(medicalRecords);
        profile.setPrescriptions(prescriptions);
        profile.setBills(bills);

        return profile;
    }

    private void validateMobileNumber(String phone) {
        if (phone == null || !phone.matches("^[0-9]{10}$")) {
            throw new BadRequestException("Mobile number must contain exactly 10 digits.");
        }
    }

    private PatientResponseDto mapToDto(Patient patient) {
        PatientResponseDto dto = new PatientResponseDto();
        dto.setId(patient.getId());
        dto.setPatientRegNo(patient.getPatientRegNo());
        dto.setFullName(patient.getFullName());
        dto.setDateOfBirth(patient.getDateOfBirth());
        dto.setAge(patient.getAge());
        dto.setGender(patient.getGender());
        dto.setBloodGroup(patient.getBloodGroup());
        dto.setPhone(patient.getPhone());
        dto.setEmail(patient.getEmail());
        dto.setAddress(patient.getAddress());
        dto.setEmergencyContactName(patient.getEmergencyContactName());
        dto.setEmergencyContactPhone(patient.getEmergencyContactPhone());
        dto.setAllergies(patient.getAllergies());
        dto.setMedicalHistory(patient.getMedicalHistory());
        dto.setCreatedAt(patient.getCreatedAt());
        return dto;
    }
}
