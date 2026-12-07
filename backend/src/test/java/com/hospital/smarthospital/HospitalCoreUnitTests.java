package com.hospital.smarthospital;

import com.hospital.smarthospital.dto.appointment.AppointmentRequestDto;
import com.hospital.smarthospital.dto.billing.PaymentRequestDto;
import com.hospital.smarthospital.dto.patient.PatientRequestDto;
import com.hospital.smarthospital.entity.*;
import com.hospital.smarthospital.exception.BadRequestException;
import com.hospital.smarthospital.repository.*;
import com.hospital.smarthospital.service.AuditLogService;
import com.hospital.smarthospital.service.NotificationService;
import com.hospital.smarthospital.service.impl.AppointmentServiceImpl;
import com.hospital.smarthospital.service.impl.BillingServiceImpl;
import com.hospital.smarthospital.service.impl.PatientServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HospitalCoreUnitTests {

    @Mock private AppointmentRepository appointmentRepository;
    @Mock private PatientRepository patientRepository;
    @Mock private DoctorRepository doctorRepository;
    @Mock private DepartmentRepository departmentRepository;
    @Mock private DoctorAvailabilityRepository doctorAvailabilityRepository;
    @Mock private UserRepository userRepository;
    @Mock private BillRepository billRepository;
    @Mock private BillItemRepository billItemRepository;
    @Mock private PaymentRepository paymentRepository;
    @Mock private MedicalRecordRepository medicalRecordRepository;
    @Mock private PrescriptionRepository prescriptionRepository;
    @Mock private AuditLogService auditLogService;
    @Mock private NotificationService notificationService;

    @InjectMocks private AppointmentServiceImpl appointmentService;
    @InjectMocks private BillingServiceImpl billingService;
    @InjectMocks private PatientServiceImpl patientService;

    @Test
    void testBillAutomaticTotalAndPartialPaymentCalculation() {
        Bill bill = new Bill();
        bill.setConsultationCharges(new BigDecimal("800.00"));
        bill.setProcedureCharges(new BigDecimal("400.00"));
        bill.setMedicineCharges(new BigDecimal("300.00"));
        bill.setOtherCharges(new BigDecimal("100.00"));
        bill.setDiscountAmount(new BigDecimal("100.00"));
        bill.setTaxAmount(new BigDecimal("50.00"));

        bill.recalculateTotals();

        assertEquals(new BigDecimal("1600.00"), bill.getSubtotal());
        assertEquals(new BigDecimal("1550.00"), bill.getTotalAmount());
        assertEquals(new BigDecimal("1550.00"), bill.getRemainingBalance());
        assertEquals("PENDING", bill.getPaymentStatus());

        // Partial payment
        bill.setPaidAmount(new BigDecimal("1000.00"));
        bill.recalculateTotals();
        assertEquals(new BigDecimal("550.00"), bill.getRemainingBalance());
        assertEquals("PARTIALLY_PAID", bill.getPaymentStatus());

        // Remaining balance settled
        bill.setPaidAmount(new BigDecimal("1550.00"));
        bill.recalculateTotals();
        assertEquals(new BigDecimal("0.00"), bill.getRemainingBalance());
        assertEquals("PAID", bill.getPaymentStatus());
    }

    @Test
    void testPreventConflictingAppointmentBooking() {
        Patient patient = new Patient();
        patient.setId(1L);
        patient.setFullName("Rohan Kulkarni");

        Department dept = new Department();
        dept.setId(1L);
        dept.setName("Cardiology");

        Doctor doctor = new Doctor();
        doctor.setId(1L);
        doctor.setFullName("Dr. Amit Sharma");
        doctor.setDepartment(dept);

        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(dept));
        when(appointmentRepository.existsByDoctorIdAndAppointmentDateAndAppointmentTimeAndStatusNot(
                1L, LocalDate.of(2026, 12, 10), LocalTime.of(10, 0), "CANCELLED"))
                .thenReturn(true);

        AppointmentRequestDto req = new AppointmentRequestDto();
        req.setPatientId(1L);
        req.setDoctorId(1L);
        req.setDepartmentId(1L);
        req.setAppointmentDate(LocalDate.of(2026, 12, 10));
        req.setAppointmentTime(LocalTime.of(10, 0));

        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> appointmentService.bookAppointment(req, "receptionist", "127.0.0.1"));
        assertTrue(ex.getMessage().contains("already has a booked appointment"));
        verify(appointmentRepository, never()).save(any());
    }

    @Test
    void testPatientAgeCalculationAndDuplicatePhonePrevention() {
        Patient p = new Patient();
        p.setDateOfBirth(LocalDate.now().minusYears(30));
        assertEquals(30, p.getAge());

        when(patientRepository.existsByPhone("9876543210")).thenReturn(true);
        PatientRequestDto dto = new PatientRequestDto();
        dto.setFullName("Test User");
        dto.setDateOfBirth(LocalDate.of(1995, 5, 1));
        dto.setGender("MALE");
        dto.setPhone("9876543210");

        assertThrows(BadRequestException.class,
                () -> patientService.createPatient(dto, "admin", "127.0.0.1"));
    }

    @Test
    void testRecordMultiplePaymentsUpdatesBillBalance() {
        Patient patient = new Patient();
        patient.setId(1L);
        patient.setFullName("Karan Singhania");

        Bill bill = new Bill();
        bill.setId(10L);
        bill.setBillNumber("INV-2026-010");
        bill.setPatient(patient);
        bill.setConsultationCharges(new BigDecimal("1000.00"));
        bill.recalculateTotals();

        when(billRepository.findById(10L)).thenReturn(Optional.of(bill));
        when(paymentRepository.count()).thenReturn(0L);
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));
        when(billRepository.save(any(Bill.class))).thenAnswer(inv -> inv.getArgument(0));

        PaymentRequestDto pay1 = new PaymentRequestDto();
        pay1.setBillId(10L);
        pay1.setAmountPaid(new BigDecimal("400.00"));
        pay1.setPaymentMethod("UPI");

        billingService.recordPayment(pay1, "receptionist", "127.0.0.1");
        assertEquals("PARTIALLY_PAID", bill.getPaymentStatus());
        assertEquals(new BigDecimal("600.00"), bill.getRemainingBalance());

        PaymentRequestDto pay2 = new PaymentRequestDto();
        pay2.setBillId(10L);
        pay2.setAmountPaid(new BigDecimal("600.00"));
        pay2.setPaymentMethod("CASH");

        billingService.recordPayment(pay2, "receptionist", "127.0.0.1");
        assertEquals("PAID", bill.getPaymentStatus());
        assertEquals(new BigDecimal("0.00"), bill.getRemainingBalance());
    }
}
