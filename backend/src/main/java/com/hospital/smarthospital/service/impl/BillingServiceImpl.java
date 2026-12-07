package com.hospital.smarthospital.service.impl;

import com.hospital.smarthospital.dto.billing.*;
import com.hospital.smarthospital.entity.*;
import com.hospital.smarthospital.exception.BadRequestException;
import com.hospital.smarthospital.exception.ResourceNotFoundException;
import com.hospital.smarthospital.repository.*;
import com.hospital.smarthospital.service.AuditLogService;
import com.hospital.smarthospital.service.BillingService;
import com.hospital.smarthospital.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BillingServiceImpl implements BillingService {

    @Autowired
    private BillRepository billRepository;

    @Autowired
    private BillItemRepository billItemRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private NotificationService notificationService;

    @Override
    @Transactional
    public BillResponseDto generateBill(BillRequestDto dto, String username, String clientIp) {
        Patient patient = patientRepository.findById(dto.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + dto.getPatientId()));

        Appointment appointment = null;
        if (dto.getAppointmentId() != null) {
            appointment = appointmentRepository.findById(dto.getAppointmentId()).orElse(null);
        }

        int year = LocalDate.now().getYear();
        long count = billRepository.count() + 1;
        String billNumber = String.format("INV-%d-%03d", year, count);

        Bill bill = new Bill();
        bill.setBillNumber(billNumber);
        bill.setPatient(patient);
        bill.setAppointment(appointment);
        bill.setBillDate(dto.getBillDate());
        bill.setConsultationCharges(dto.getConsultationCharges() != null ? dto.getConsultationCharges() : BigDecimal.ZERO);
        bill.setProcedureCharges(dto.getProcedureCharges() != null ? dto.getProcedureCharges() : BigDecimal.ZERO);
        bill.setMedicineCharges(dto.getMedicineCharges() != null ? dto.getMedicineCharges() : BigDecimal.ZERO);
        bill.setOtherCharges(dto.getOtherCharges() != null ? dto.getOtherCharges() : BigDecimal.ZERO);
        bill.setDiscountAmount(dto.getDiscountAmount() != null ? dto.getDiscountAmount() : BigDecimal.ZERO);
        bill.setTaxAmount(dto.getTaxAmount() != null ? dto.getTaxAmount() : BigDecimal.ZERO);
        bill.setNotes(dto.getNotes());

        if (dto.getBillItems() != null) {
            for (BillItemDto itemDto : dto.getBillItems()) {
                BillItem item = new BillItem();
                item.setItemType(itemDto.getItemType());
                item.setItemDescription(itemDto.getItemDescription());
                item.setQuantity(itemDto.getQuantity());
                item.setUnitPrice(itemDto.getUnitPrice());
                bill.addItem(item);
            }
        }

        bill.recalculateTotals();
        Bill saved = billRepository.save(bill);

        notificationService.createNotification(
                null,
                patient.getId(),
                "NEW_INVOICE",
                "New Invoice Generated",
                "Invoice " + saved.getBillNumber() + " generated for total amount Rs. " + saved.getTotalAmount()
        );

        auditLogService.logAction(
                null,
                username,
                "RECEPTIONIST",
                "CREATE_BILL",
                "BILLING",
                saved.getBillNumber(),
                "Generated bill for " + patient.getFullName() + " | Total: " + saved.getTotalAmount(),
                clientIp
        );

        return mapToDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public BillResponseDto getBillById(Long id) {
        Bill bill = billRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bill not found with id: " + id));
        return mapToDto(bill);
    }

    @Override
    @Transactional(readOnly = true)
    public BillResponseDto getBillByNumber(String billNumber) {
        Bill bill = billRepository.findByBillNumber(billNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Bill not found with invoice number: " + billNumber));
        return mapToDto(bill);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BillResponseDto> getAllBills() {
        return billRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BillResponseDto> getBillsByPatient(Long patientId) {
        return billRepository.findByPatientIdOrderByBillDateDesc(patientId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BillResponseDto> filterBills(String status, LocalDate startDate, LocalDate endDate) {
        String cleanStatus = (status != null && !status.isBlank() && !status.equalsIgnoreCase("ALL")) ? status.toUpperCase() : null;
        return billRepository.filterBills(cleanStatus, startDate, endDate).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public PaymentResponseDto recordPayment(PaymentRequestDto dto, String username, String clientIp) {
        Bill bill = billRepository.findById(dto.getBillId())
                .orElseThrow(() -> new ResourceNotFoundException("Bill not found with id: " + dto.getBillId()));

        if (dto.getAmountPaid().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Payment amount must be greater than zero");
        }

        if (bill.getRemainingBalance().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("This invoice has already been fully settled");
        }

        int year = LocalDate.now().getYear();
        long count = paymentRepository.count() + 1;
        String receiptNumber = String.format("REC-%d-%03d", year, count);

        User receiver = null;
        if (username != null) {
            receiver = userRepository.findByUsername(username).orElse(null);
        }

        Payment payment = new Payment();
        payment.setReceiptNumber(receiptNumber);
        payment.setBill(bill);
        payment.setAmountPaid(dto.getAmountPaid());
        payment.setPaymentMethod(dto.getPaymentMethod().toUpperCase());
        payment.setTransactionReference(dto.getTransactionReference());
        payment.setPaymentDate(LocalDateTime.now());
        payment.setReceivedByUser(receiver);
        payment.setPaymentStatus("SUCCESS");

        Payment savedPayment = paymentRepository.save(payment);

        // Update bill paid amount and remaining balance
        bill.setPaidAmount(bill.getPaidAmount().add(dto.getAmountPaid()));
        bill.recalculateTotals();
        billRepository.save(bill);

        notificationService.createNotification(
                receiver != null ? receiver.getId() : null,
                bill.getPatient().getId(),
                "PAYMENT_RECEIVED",
                "Payment Recorded",
                "Payment of Rs. " + dto.getAmountPaid() + " received against " + bill.getBillNumber()
                        + " (Receipt: " + receiptNumber + "). Balance: Rs. " + bill.getRemainingBalance()
        );

        auditLogService.logAction(
                receiver != null ? receiver.getId() : null,
                username,
                "RECEPTIONIST",
                "RECORD_PAYMENT",
                "BILLING",
                receiptNumber,
                "Received payment Rs. " + dto.getAmountPaid() + " via " + dto.getPaymentMethod() + " for bill " + bill.getBillNumber(),
                clientIp
        );

        return mapPaymentToDto(savedPayment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponseDto> getPaymentsByBill(Long billId) {
        return paymentRepository.findByBillIdOrderByPaymentDateDesc(billId).stream()
                .map(this::mapPaymentToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponseDto> getAllPayments() {
        return paymentRepository.findAll().stream()
                .map(this::mapPaymentToDto)
                .collect(Collectors.toList());
    }

    private BillResponseDto mapToDto(Bill b) {
        BillResponseDto dto = new BillResponseDto();
        dto.setId(b.getId());
        dto.setBillNumber(b.getBillNumber());

        dto.setPatientId(b.getPatient().getId());
        dto.setPatientName(b.getPatient().getFullName());
        dto.setPatientRegNo(b.getPatient().getPatientRegNo());
        dto.setPatientPhone(b.getPatient().getPhone());
        dto.setPatientAddress(b.getPatient().getAddress());

        if (b.getAppointment() != null) {
            dto.setAppointmentId(b.getAppointment().getId());
            dto.setAppointmentNumber(b.getAppointment().getAppointmentNumber());
        }

        dto.setBillDate(b.getBillDate());
        dto.setConsultationCharges(b.getConsultationCharges());
        dto.setProcedureCharges(b.getProcedureCharges());
        dto.setMedicineCharges(b.getMedicineCharges());
        dto.setOtherCharges(b.getOtherCharges());
        dto.setSubtotal(b.getSubtotal());
        dto.setDiscountAmount(b.getDiscountAmount());
        dto.setTaxAmount(b.getTaxAmount());
        dto.setTotalAmount(b.getTotalAmount());
        dto.setPaidAmount(b.getPaidAmount());
        dto.setRemainingBalance(b.getRemainingBalance());
        dto.setPaymentStatus(b.getPaymentStatus());
        dto.setNotes(b.getNotes());
        dto.setCreatedAt(b.getCreatedAt());

        List<BillItemDto> items = b.getBillItems().stream()
                .map(i -> new BillItemDto(i.getId(), i.getItemType(), i.getItemDescription(), i.getQuantity(), i.getUnitPrice(), i.getTotalPrice()))
                .collect(Collectors.toList());
        dto.setBillItems(items);

        List<PaymentResponseDto> payments = paymentRepository.findByBillIdOrderByPaymentDateDesc(b.getId()).stream()
                .map(this::mapPaymentToDto)
                .collect(Collectors.toList());
        dto.setPayments(payments);

        return dto;
    }

    private PaymentResponseDto mapPaymentToDto(Payment p) {
        PaymentResponseDto dto = new PaymentResponseDto();
        dto.setId(p.getId());
        dto.setReceiptNumber(p.getReceiptNumber());
        dto.setBillId(p.getBill().getId());
        dto.setBillNumber(p.getBill().getBillNumber());
        dto.setAmountPaid(p.getAmountPaid());
        dto.setPaymentMethod(p.getPaymentMethod());
        dto.setTransactionReference(p.getTransactionReference());
        dto.setPaymentDate(p.getPaymentDate());
        if (p.getReceivedByUser() != null) {
            dto.setReceivedByUsername(p.getReceivedByUser().getUsername());
        }
        dto.setPaymentStatus(p.getPaymentStatus());
        return dto;
    }
}
