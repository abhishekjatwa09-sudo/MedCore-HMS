package com.hospital.smarthospital;

import com.hospital.smarthospital.dto.common.ApiResponse;
import com.hospital.smarthospital.dto.patient.PatientRequestDto;
import com.hospital.smarthospital.dto.patient.PatientResponseDto;
import com.hospital.smarthospital.entity.Patient;
import com.hospital.smarthospital.exception.BadRequestException;
import com.hospital.smarthospital.exception.GlobalExceptionHandler;
import com.hospital.smarthospital.repository.*;
import com.hospital.smarthospital.service.AuditLogService;
import com.hospital.smarthospital.service.impl.PatientServiceImpl;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PatientPhoneValidationTest {

    private static Validator validator;

    @Mock private PatientRepository patientRepository;
    @Mock private AppointmentRepository appointmentRepository;
    @Mock private MedicalRecordRepository medicalRecordRepository;
    @Mock private PrescriptionRepository prescriptionRepository;
    @Mock private BillRepository billRepository;
    @Mock private AuditLogService auditLogService;

    @InjectMocks private PatientServiceImpl patientService;

    @BeforeAll
    static void setupValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    private PatientRequestDto buildValidPatientDto(String phone) {
        PatientRequestDto dto = new PatientRequestDto();
        dto.setFullName("Aarav Sharma");
        dto.setDateOfBirth(LocalDate.of(1998, 7, 15));
        dto.setGender("MALE");
        dto.setPhone(phone);
        return dto;
    }

    @Test
    void testValidTenDigitMobile_9876543210_AcceptedWhenNotRegistered() {
        PatientRequestDto dto = buildValidPatientDto("9876543210");
        Set<ConstraintViolation<PatientRequestDto>> violations = validator.validate(dto);
        assertTrue(violations.isEmpty(), "Expected no DTO validation errors for 9876543210");

        when(patientRepository.existsByPhone("9876543210")).thenReturn(false);
        when(patientRepository.count()).thenReturn(6L);
        when(patientRepository.saveAndFlush(any(Patient.class))).thenAnswer(inv -> {
            Patient saved = inv.getArgument(0);
            saved.setId(7L);
            return saved;
        });

        PatientResponseDto res = patientService.createPatient(dto, "admin", "127.0.0.1");
        assertEquals("9876543210", res.getPhone());
        assertEquals("Aarav Sharma", res.getFullName());
    }

    @Test
    void testNineDigits_987654321_Rejected() {
        PatientRequestDto dto = buildValidPatientDto("987654321");
        Set<ConstraintViolation<PatientRequestDto>> violations = validator.validate(dto);
        assertFalse(violations.isEmpty());
        assertEquals("Mobile number must contain exactly 10 digits.", violations.iterator().next().getMessage());

        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> patientService.createPatient(dto, "admin", "127.0.0.1"));
        assertEquals("Mobile number must contain exactly 10 digits.", ex.getMessage());
        verify(patientRepository, never()).saveAndFlush(any());
    }

    @Test
    void testElevenDigits_98765432101_Rejected() {
        PatientRequestDto dto = buildValidPatientDto("98765432101");
        Set<ConstraintViolation<PatientRequestDto>> violations = validator.validate(dto);
        assertFalse(violations.isEmpty());
        assertEquals("Mobile number must contain exactly 10 digits.", violations.iterator().next().getMessage());

        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> patientService.createPatient(dto, "admin", "127.0.0.1"));
        assertEquals("Mobile number must contain exactly 10 digits.", ex.getMessage());
        verify(patientRepository, never()).saveAndFlush(any());
    }

    @Test
    void testAlphanumeric_98765abc10_Rejected() {
        PatientRequestDto dto = buildValidPatientDto("98765abc10");
        Set<ConstraintViolation<PatientRequestDto>> violations = validator.validate(dto);
        assertFalse(violations.isEmpty());
        assertEquals("Mobile number must contain exactly 10 digits.", violations.iterator().next().getMessage());

        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> patientService.createPatient(dto, "admin", "127.0.0.1"));
        assertEquals("Mobile number must contain exactly 10 digits.", ex.getMessage());
        verify(patientRepository, never()).saveAndFlush(any());
    }

    @Test
    void testAlreadyRegisteredMobileNumber_RejectedWithClearMessage() {
        PatientRequestDto dto = buildValidPatientDto("9822011223");
        when(patientRepository.existsByPhone("9822011223")).thenReturn(true);

        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> patientService.createPatient(dto, "receptionist", "127.0.0.1"));
        assertEquals("This mobile number is already registered.", ex.getMessage());
        verify(patientRepository, never()).saveAndFlush(any());
    }

    @Test
    void testNewValidTenDigitNumber_9123456789_Accepted() {
        PatientRequestDto dto = buildValidPatientDto("9123456789");
        Set<ConstraintViolation<PatientRequestDto>> violations = validator.validate(dto);
        assertTrue(violations.isEmpty());

        when(patientRepository.existsByPhone("9123456789")).thenReturn(false);
        when(patientRepository.count()).thenReturn(7L);
        when(patientRepository.saveAndFlush(any(Patient.class))).thenAnswer(inv -> {
            Patient saved = inv.getArgument(0);
            saved.setId(8L);
            return saved;
        });

        PatientResponseDto res = patientService.createPatient(dto, "receptionist", "127.0.0.1");
        assertEquals("9123456789", res.getPhone());
    }

    @Test
    void testUpdatePatientDuplicatePhone_Rejected() {
        Patient existing = new Patient();
        existing.setId(2L);
        existing.setPatientRegNo("PAT-2026-002");
        existing.setPhone("9845033445");

        when(patientRepository.findById(2L)).thenReturn(Optional.of(existing));
        when(patientRepository.existsByPhoneAndIdNot("9822011223", 2L)).thenReturn(true);

        PatientRequestDto dto = buildValidPatientDto("9822011223");
        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> patientService.updatePatient(2L, dto, "admin", "127.0.0.1"));
        assertEquals("This mobile number is already registered.", ex.getMessage());
    }

    @Test
    void testConcurrentUniqueAndCheckConstraintViolation_HandledGracefully() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();

        DataIntegrityViolationException dupEx = new DataIntegrityViolationException(
                "could not execute statement",
                new RuntimeException("Duplicate entry '9876543210' for key 'patients.uk_patients_phone'")
        );
        ResponseEntity<ApiResponse<Void>> dupResp = handler.handleDataIntegrityViolation(dupEx);
        assertEquals(HttpStatus.CONFLICT, dupResp.getStatusCode());
        assertEquals("This mobile number is already registered.", dupResp.getBody().getMessage());

        DataIntegrityViolationException chkEx = new DataIntegrityViolationException(
                "could not execute statement",
                new RuntimeException("Check constraint 'chk_patients_phone_10_digits' is violated.")
        );
        ResponseEntity<ApiResponse<Void>> chkResp = handler.handleDataIntegrityViolation(chkEx);
        assertEquals(HttpStatus.BAD_REQUEST, chkResp.getStatusCode());
        assertEquals("Mobile number must contain exactly 10 digits.", chkResp.getBody().getMessage());
    }
}
