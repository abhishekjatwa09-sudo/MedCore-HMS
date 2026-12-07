package com.hospital.smarthospital.service.impl;

import com.hospital.smarthospital.dto.appointment.AppointmentRequestDto;
import com.hospital.smarthospital.dto.appointment.AppointmentResponseDto;
import com.hospital.smarthospital.dto.appointment.SlotDto;
import com.hospital.smarthospital.entity.*;
import com.hospital.smarthospital.exception.BadRequestException;
import com.hospital.smarthospital.exception.ResourceNotFoundException;
import com.hospital.smarthospital.repository.*;
import com.hospital.smarthospital.service.AppointmentService;
import com.hospital.smarthospital.service.AuditLogService;
import com.hospital.smarthospital.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AppointmentServiceImpl implements AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PatientRepository patientRepository;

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

    @Autowired
    private NotificationService notificationService;

    @Override
    @Transactional
    public AppointmentResponseDto bookAppointment(AppointmentRequestDto dto, String username, String clientIp) {
        Patient patient = patientRepository.findById(dto.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + dto.getPatientId()));

        Doctor doctor = doctorRepository.findById(dto.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + dto.getDoctorId()));

        Department department = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + dto.getDepartmentId()));

        // Prevent duplicate bookings
        boolean isConflict = appointmentRepository.existsByDoctorIdAndAppointmentDateAndAppointmentTimeAndStatusNot(
                doctor.getId(), dto.getAppointmentDate(), dto.getAppointmentTime(), "CANCELLED"
        );
        if (isConflict) {
            throw new BadRequestException("Doctor " + doctor.getFullName() + " already has a booked appointment on "
                    + dto.getAppointmentDate() + " at " + dto.getAppointmentTime() + ". Please select another slot.");
        }

        int year = LocalDate.now().getYear();
        long count = appointmentRepository.count() + 1;
        String aptNumber = String.format("APT-%d-%03d", year, count);

        Appointment apt = new Appointment();
        apt.setAppointmentNumber(aptNumber);
        apt.setPatient(patient);
        apt.setDoctor(doctor);
        apt.setDepartment(department);
        apt.setAppointmentDate(dto.getAppointmentDate());
        apt.setAppointmentTime(dto.getAppointmentTime());
        apt.setStatus(dto.getStatus() != null && !dto.getStatus().isBlank() ? dto.getStatus().toUpperCase() : "PENDING");
        apt.setReason(dto.getReason());

        if (username != null) {
            User user = userRepository.findByUsername(username).orElse(null);
            apt.setCreatedByUser(user);
        }

        Appointment saved = appointmentRepository.save(apt);

        // Send notifications
        notificationService.createNotification(
                saved.getDoctor().getUser() != null ? saved.getDoctor().getUser().getId() : null,
                saved.getPatient().getId(),
                "NEW_APPOINTMENT",
                "New Appointment Scheduled",
                "Appointment " + saved.getAppointmentNumber() + " scheduled for " + saved.getPatient().getFullName()
                        + " with " + saved.getDoctor().getFullName() + " on " + saved.getAppointmentDate() + " at " + saved.getAppointmentTime()
        );

        auditLogService.logAction(
                null,
                username,
                "USER",
                "BOOK_APPOINTMENT",
                "APPOINTMENT",
                saved.getAppointmentNumber(),
                "Booked appointment for " + patient.getFullName() + " with " + doctor.getFullName(),
                clientIp
        );

        return mapToDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public AppointmentResponseDto getAppointmentById(Long id) {
        Appointment apt = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + id));
        return mapToDto(apt);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppointmentResponseDto> getAllAppointments() {
        return appointmentRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppointmentResponseDto> filterAppointments(Long doctorId, Long departmentId, String status, LocalDate date) {
        String cleanStatus = (status != null && !status.isBlank() && !status.equalsIgnoreCase("ALL")) ? status.toUpperCase() : null;
        return appointmentRepository.filterAppointments(doctorId, departmentId, cleanStatus, date).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AppointmentResponseDto updateAppointmentStatus(Long id, String status, String username, String clientIp) {
        Appointment apt = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + id));

        String upperStatus = status.toUpperCase();
        if (!upperStatus.equals("PENDING") && !upperStatus.equals("CONFIRMED") && !upperStatus.equals("COMPLETED") && !upperStatus.equals("CANCELLED")) {
            throw new BadRequestException("Invalid status: " + status + ". Allowed: PENDING, CONFIRMED, COMPLETED, CANCELLED");
        }

        apt.setStatus(upperStatus);
        Appointment updated = appointmentRepository.save(apt);

        String notifType = upperStatus.equals("CONFIRMED") ? "APPOINTMENT_CONFIRMED" :
                           upperStatus.equals("CANCELLED") ? "APPOINTMENT_CANCELLED" : "APPOINTMENT_STATUS_UPDATE";

        notificationService.createNotification(
                updated.getDoctor().getUser() != null ? updated.getDoctor().getUser().getId() : null,
                updated.getPatient().getId(),
                notifType,
                "Appointment " + upperStatus,
                "Appointment " + updated.getAppointmentNumber() + " status updated to " + upperStatus
        );

        auditLogService.logAction(
                null,
                username,
                "USER",
                "UPDATE_APPOINTMENT_STATUS",
                "APPOINTMENT",
                updated.getAppointmentNumber(),
                "Updated status to " + upperStatus,
                clientIp
        );

        return mapToDto(updated);
    }

    @Override
    @Transactional
    public AppointmentResponseDto rescheduleAppointment(Long id, LocalDate newDate, LocalTime newTime, String username, String clientIp) {
        Appointment apt = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + id));

        boolean isConflict = appointmentRepository.existsByDoctorIdAndAppointmentDateAndAppointmentTimeAndStatusNot(
                apt.getDoctor().getId(), newDate, newTime, "CANCELLED"
        );
        if (isConflict) {
            throw new BadRequestException("Doctor " + apt.getDoctor().getFullName() + " already has a booked appointment on "
                    + newDate + " at " + newTime + ". Please select another slot.");
        }

        apt.setAppointmentDate(newDate);
        apt.setAppointmentTime(newTime);
        apt.setStatus("CONFIRMED");

        Appointment saved = appointmentRepository.save(apt);

        notificationService.createNotification(
                saved.getDoctor().getUser() != null ? saved.getDoctor().getUser().getId() : null,
                saved.getPatient().getId(),
                "APPOINTMENT_RESCHEDULED",
                "Appointment Rescheduled",
                "Appointment " + saved.getAppointmentNumber() + " rescheduled to " + newDate + " at " + newTime
        );

        auditLogService.logAction(
                null,
                username,
                "USER",
                "RESCHEDULE_APPOINTMENT",
                "APPOINTMENT",
                saved.getAppointmentNumber(),
                "Rescheduled to " + newDate + " at " + newTime,
                clientIp
        );

        return mapToDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SlotDto> getAvailableSlots(Long doctorId, LocalDate date) {
        String dayOfWeek = date.getDayOfWeek().name();
        List<DoctorAvailability> availabilities = doctorAvailabilityRepository
                .findByDoctorIdAndDayOfWeekAndActiveTrue(doctorId, dayOfWeek);

        List<SlotDto> slots = new ArrayList<>();

        if (availabilities.isEmpty()) {
            // Default morning slots if no explicit schedule defined: 09:00 - 13:00, 30 min intervals
            LocalTime cur = LocalTime.of(9, 0);
            LocalTime end = LocalTime.of(13, 0);
            while (cur.isBefore(end)) {
                boolean booked = appointmentRepository.existsByDoctorIdAndAppointmentDateAndAppointmentTimeAndStatusNot(
                        doctorId, date, cur, "CANCELLED"
                );
                slots.add(new SlotDto(cur, !booked));
                cur = cur.plusMinutes(30);
            }
        } else {
            for (DoctorAvailability da : availabilities) {
                LocalTime cur = da.getStartTime();
                LocalTime end = da.getEndTime();
                int interval = da.getSlotDurationMinutes() > 0 ? da.getSlotDurationMinutes() : 30;

                while (cur.isBefore(end)) {
                    boolean booked = appointmentRepository.existsByDoctorIdAndAppointmentDateAndAppointmentTimeAndStatusNot(
                            doctorId, date, cur, "CANCELLED"
                    );
                    slots.add(new SlotDto(cur, !booked));
                    cur = cur.plusMinutes(interval);
                }
            }
        }

        return slots;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppointmentResponseDto> getAppointmentsByPatient(Long patientId) {
        return appointmentRepository.findByPatientIdOrderByAppointmentDateDescAppointmentTimeDesc(patientId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppointmentResponseDto> getAppointmentsByDoctor(Long doctorId) {
        return appointmentRepository.findByDoctorIdOrderByAppointmentDateDescAppointmentTimeDesc(doctorId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private AppointmentResponseDto mapToDto(Appointment a) {
        AppointmentResponseDto dto = new AppointmentResponseDto();
        dto.setId(a.getId());
        dto.setAppointmentNumber(a.getAppointmentNumber());
        dto.setPatientId(a.getPatient().getId());
        dto.setPatientName(a.getPatient().getFullName());
        dto.setPatientRegNo(a.getPatient().getPatientRegNo());
        dto.setPatientPhone(a.getPatient().getPhone());

        dto.setDoctorId(a.getDoctor().getId());
        dto.setDoctorName(a.getDoctor().getFullName());
        dto.setDoctorSpecialization(a.getDoctor().getSpecialization());

        dto.setDepartmentId(a.getDepartment().getId());
        dto.setDepartmentName(a.getDepartment().getName());

        dto.setAppointmentDate(a.getAppointmentDate());
        dto.setAppointmentTime(a.getAppointmentTime());
        dto.setStatus(a.getStatus());
        dto.setReason(a.getReason());
        dto.setCreatedAt(a.getCreatedAt());
        return dto;
    }
}
