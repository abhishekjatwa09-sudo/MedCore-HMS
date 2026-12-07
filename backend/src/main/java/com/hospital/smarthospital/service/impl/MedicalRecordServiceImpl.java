package com.hospital.smarthospital.service.impl;

import com.hospital.smarthospital.dto.medicalrecord.MedicalRecordRequestDto;
import com.hospital.smarthospital.dto.medicalrecord.MedicalRecordResponseDto;
import com.hospital.smarthospital.entity.Appointment;
import com.hospital.smarthospital.entity.Doctor;
import com.hospital.smarthospital.entity.MedicalRecord;
import com.hospital.smarthospital.entity.Patient;
import com.hospital.smarthospital.exception.ResourceNotFoundException;
import com.hospital.smarthospital.repository.AppointmentRepository;
import com.hospital.smarthospital.repository.DoctorRepository;
import com.hospital.smarthospital.repository.MedicalRecordRepository;
import com.hospital.smarthospital.repository.PatientRepository;
import com.hospital.smarthospital.service.AuditLogService;
import com.hospital.smarthospital.service.MedicalRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MedicalRecordServiceImpl implements MedicalRecordService {

    @Autowired
    private MedicalRecordRepository medicalRecordRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private AuditLogService auditLogService;

    @Override
    @Transactional
    public MedicalRecordResponseDto createMedicalRecord(MedicalRecordRequestDto dto, String username, String clientIp) {
        Patient patient = patientRepository.findById(dto.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + dto.getPatientId()));

        Doctor doctor = doctorRepository.findById(dto.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + dto.getDoctorId()));

        Appointment appointment = null;
        if (dto.getAppointmentId() != null) {
            appointment = appointmentRepository.findById(dto.getAppointmentId()).orElse(null);
            if (appointment != null) {
                appointment.setStatus("COMPLETED");
                appointmentRepository.save(appointment);
            }
        }

        int year = LocalDate.now().getYear();
        long count = medicalRecordRepository.count() + 1;
        String recordNumber = String.format("MED-%d-%03d", year, count);

        MedicalRecord record = new MedicalRecord();
        record.setRecordNumber(recordNumber);
        record.setPatient(patient);
        record.setDoctor(doctor);
        record.setAppointment(appointment);
        record.setVisitDate(dto.getVisitDate());
        record.setSymptoms(dto.getSymptoms());
        record.setDiagnosis(dto.getDiagnosis());
        record.setTreatmentNotes(dto.getTreatmentNotes());
        record.setFollowUpRecommendations(dto.getFollowUpRecommendations());

        MedicalRecord saved = medicalRecordRepository.save(record);

        auditLogService.logAction(
                null,
                username,
                "DOCTOR",
                "CREATE_MEDICAL_RECORD",
                "MEDICAL_RECORD",
                saved.getRecordNumber(),
                "Created medical record for patient: " + patient.getFullName() + " | Diagnosis: " + saved.getDiagnosis(),
                clientIp
        );

        return mapToDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public MedicalRecordResponseDto getMedicalRecordById(Long id) {
        MedicalRecord record = medicalRecordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medical record not found with id: " + id));
        return mapToDto(record);
    }

    @Override
    @Transactional(readOnly = true)
    public MedicalRecordResponseDto getRecordByAppointmentId(Long appointmentId) {
        MedicalRecord record = medicalRecordRepository.findByAppointmentId(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Medical record not found for appointment id: " + appointmentId));
        return mapToDto(record);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MedicalRecordResponseDto> getAllMedicalRecords() {
        return medicalRecordRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MedicalRecordResponseDto> getRecordsByPatient(Long patientId) {
        return medicalRecordRepository.findByPatientIdOrderByVisitDateDesc(patientId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MedicalRecordResponseDto> getRecordsByDoctor(Long doctorId) {
        return medicalRecordRepository.findByDoctorIdOrderByVisitDateDesc(doctorId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public MedicalRecordResponseDto updateMedicalRecord(Long id, MedicalRecordRequestDto dto, String username, String clientIp) {
        MedicalRecord record = medicalRecordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medical record not found with id: " + id));

        record.setVisitDate(dto.getVisitDate());
        record.setSymptoms(dto.getSymptoms());
        record.setDiagnosis(dto.getDiagnosis());
        record.setTreatmentNotes(dto.getTreatmentNotes());
        record.setFollowUpRecommendations(dto.getFollowUpRecommendations());

        MedicalRecord updated = medicalRecordRepository.save(record);

        auditLogService.logAction(
                null,
                username,
                "DOCTOR",
                "UPDATE_MEDICAL_RECORD",
                "MEDICAL_RECORD",
                updated.getRecordNumber(),
                "Updated medical record diagnosis/notes for patient: " + updated.getPatient().getFullName(),
                clientIp
        );

        return mapToDto(updated);
    }

    private MedicalRecordResponseDto mapToDto(MedicalRecord r) {
        MedicalRecordResponseDto dto = new MedicalRecordResponseDto();
        dto.setId(r.getId());
        dto.setRecordNumber(r.getRecordNumber());

        dto.setPatientId(r.getPatient().getId());
        dto.setPatientName(r.getPatient().getFullName());
        dto.setPatientRegNo(r.getPatient().getPatientRegNo());
        dto.setPatientBloodGroup(r.getPatient().getBloodGroup());
        dto.setPatientAllergies(r.getPatient().getAllergies());

        dto.setDoctorId(r.getDoctor().getId());
        dto.setDoctorName(r.getDoctor().getFullName());
        dto.setDoctorSpecialization(r.getDoctor().getSpecialization());

        if (r.getAppointment() != null) {
            dto.setAppointmentId(r.getAppointment().getId());
            dto.setAppointmentNumber(r.getAppointment().getAppointmentNumber());
        }

        dto.setVisitDate(r.getVisitDate());
        dto.setSymptoms(r.getSymptoms());
        dto.setDiagnosis(r.getDiagnosis());
        dto.setTreatmentNotes(r.getTreatmentNotes());
        dto.setFollowUpRecommendations(r.getFollowUpRecommendations());
        dto.setCreatedAt(r.getCreatedAt());

        return dto;
    }
}
