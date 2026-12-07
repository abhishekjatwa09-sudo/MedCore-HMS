package com.hospital.smarthospital.service.impl;

import com.hospital.smarthospital.dto.prescription.PrescriptionItemDto;
import com.hospital.smarthospital.dto.prescription.PrescriptionRequestDto;
import com.hospital.smarthospital.dto.prescription.PrescriptionResponseDto;
import com.hospital.smarthospital.entity.*;
import com.hospital.smarthospital.exception.ResourceNotFoundException;
import com.hospital.smarthospital.repository.AppointmentRepository;
import com.hospital.smarthospital.repository.DoctorRepository;
import com.hospital.smarthospital.repository.PatientRepository;
import com.hospital.smarthospital.repository.PrescriptionRepository;
import com.hospital.smarthospital.service.AuditLogService;
import com.hospital.smarthospital.service.PrescriptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PrescriptionServiceImpl implements PrescriptionService {

    @Autowired
    private PrescriptionRepository prescriptionRepository;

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
    public PrescriptionResponseDto createPrescription(PrescriptionRequestDto dto, String username, String clientIp) {
        Patient patient = patientRepository.findById(dto.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + dto.getPatientId()));

        Doctor doctor = doctorRepository.findById(dto.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + dto.getDoctorId()));

        Appointment appointment = null;
        if (dto.getAppointmentId() != null) {
            appointment = appointmentRepository.findById(dto.getAppointmentId()).orElse(null);
        }

        int year = LocalDate.now().getYear();
        long count = prescriptionRepository.count() + 1;
        String prescriptionNumber = String.format("RX-%d-%03d", year, count);

        Prescription prescription = new Prescription();
        prescription.setPrescriptionNumber(prescriptionNumber);
        prescription.setPatient(patient);
        prescription.setDoctor(doctor);
        prescription.setAppointment(appointment);
        prescription.setPrescriptionDate(dto.getPrescriptionDate());
        prescription.setGeneralAdvice(dto.getGeneralAdvice());

        if (dto.getPrescriptionItems() != null) {
            for (PrescriptionItemDto itemDto : dto.getPrescriptionItems()) {
                PrescriptionItem item = new PrescriptionItem();
                item.setMedicineName(itemDto.getMedicineName());
                item.setDosage(itemDto.getDosage());
                item.setFrequency(itemDto.getFrequency());
                item.setDuration(itemDto.getDuration());
                item.setInstructions(itemDto.getInstructions());
                prescription.addItem(item);
            }
        }

        Prescription saved = prescriptionRepository.save(prescription);

        auditLogService.logAction(
                null,
                username,
                "DOCTOR",
                "CREATE_PRESCRIPTION",
                "PRESCRIPTION",
                saved.getPrescriptionNumber(),
                "Prescribed " + saved.getPrescriptionItems().size() + " medications for patient: " + patient.getFullName(),
                clientIp
        );

        return mapToDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PrescriptionResponseDto getPrescriptionById(Long id) {
        Prescription p = prescriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prescription not found with id: " + id));
        return mapToDto(p);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PrescriptionResponseDto> getAllPrescriptions() {
        return prescriptionRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PrescriptionResponseDto> getPrescriptionsByPatient(Long patientId) {
        return prescriptionRepository.findByPatientIdOrderByPrescriptionDateDesc(patientId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PrescriptionResponseDto> getPrescriptionsByDoctor(Long doctorId) {
        return prescriptionRepository.findByDoctorIdOrderByPrescriptionDateDesc(doctorId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PrescriptionResponseDto> getPrescriptionsByAppointment(Long appointmentId) {
        return prescriptionRepository.findByAppointmentId(appointmentId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private PrescriptionResponseDto mapToDto(Prescription p) {
        PrescriptionResponseDto dto = new PrescriptionResponseDto();
        dto.setId(p.getId());
        dto.setPrescriptionNumber(p.getPrescriptionNumber());

        dto.setPatientId(p.getPatient().getId());
        dto.setPatientName(p.getPatient().getFullName());
        dto.setPatientRegNo(p.getPatient().getPatientRegNo());
        dto.setPatientAge(p.getPatient().getAge());
        dto.setPatientGender(p.getPatient().getGender());

        dto.setDoctorId(p.getDoctor().getId());
        dto.setDoctorName(p.getDoctor().getFullName());
        dto.setDoctorSpecialization(p.getDoctor().getSpecialization());
        dto.setDoctorQualification(p.getDoctor().getQualification());

        if (p.getAppointment() != null) {
            dto.setAppointmentId(p.getAppointment().getId());
            dto.setAppointmentNumber(p.getAppointment().getAppointmentNumber());
        }

        dto.setPrescriptionDate(p.getPrescriptionDate());
        dto.setGeneralAdvice(p.getGeneralAdvice());
        dto.setCreatedAt(p.getCreatedAt());

        List<PrescriptionItemDto> items = p.getPrescriptionItems().stream()
                .map(i -> new PrescriptionItemDto(i.getId(), i.getMedicineName(), i.getDosage(), i.getFrequency(), i.getDuration(), i.getInstructions()))
                .collect(Collectors.toList());
        dto.setPrescriptionItems(items);

        return dto;
    }
}
