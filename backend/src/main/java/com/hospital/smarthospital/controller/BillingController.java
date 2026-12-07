package com.hospital.smarthospital.controller;

import com.hospital.smarthospital.dto.billing.BillRequestDto;
import com.hospital.smarthospital.dto.billing.BillResponseDto;
import com.hospital.smarthospital.dto.billing.PaymentRequestDto;
import com.hospital.smarthospital.dto.billing.PaymentResponseDto;
import com.hospital.smarthospital.dto.common.ApiResponse;
import com.hospital.smarthospital.service.BillingService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping
public class BillingController {

    @Autowired
    private BillingService billingService;

    // --- BILLING ENDPOINTS ---

    @GetMapping("/api/billing")
    public ResponseEntity<ApiResponse<List<BillResponseDto>>> getAllBills() {
        return ResponseEntity.ok(ApiResponse.success(billingService.getAllBills()));
    }

    @GetMapping("/api/billing/{id}")
    public ResponseEntity<ApiResponse<BillResponseDto>> getBillById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(billingService.getBillById(id)));
    }

    @GetMapping("/api/billing/number/{billNumber}")
    public ResponseEntity<ApiResponse<BillResponseDto>> getBillByNumber(@PathVariable String billNumber) {
        return ResponseEntity.ok(ApiResponse.success(billingService.getBillByNumber(billNumber)));
    }

    @GetMapping("/api/billing/patient/{patientId}")
    public ResponseEntity<ApiResponse<List<BillResponseDto>>> getBillsByPatient(@PathVariable Long patientId) {
        return ResponseEntity.ok(ApiResponse.success(billingService.getBillsByPatient(patientId)));
    }

    @GetMapping("/api/billing/filter")
    public ResponseEntity<ApiResponse<List<BillResponseDto>>> filterBills(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(ApiResponse.success(billingService.filterBills(status, startDate, endDate)));
    }

    @PostMapping("/api/billing")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_RECEPTIONIST')")
    public ResponseEntity<ApiResponse<BillResponseDto>> generateBill(
            @Valid @RequestBody BillRequestDto dto,
            Authentication auth,
            HttpServletRequest request) {
        String username = auth.getName();
        String clientIp = request.getRemoteAddr();
        BillResponseDto generated = billingService.generateBill(dto, username, clientIp);
        return new ResponseEntity<>(ApiResponse.success("Invoice generated successfully", generated), HttpStatus.CREATED);
    }

    // --- PAYMENT ENDPOINTS ---

    @GetMapping("/api/payments")
    public ResponseEntity<ApiResponse<List<PaymentResponseDto>>> getAllPayments() {
        return ResponseEntity.ok(ApiResponse.success(billingService.getAllPayments()));
    }

    @GetMapping("/api/payments/bill/{billId}")
    public ResponseEntity<ApiResponse<List<PaymentResponseDto>>> getPaymentsByBill(@PathVariable Long billId) {
        return ResponseEntity.ok(ApiResponse.success(billingService.getPaymentsByBill(billId)));
    }

    @PostMapping("/api/payments")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_RECEPTIONIST')")
    public ResponseEntity<ApiResponse<PaymentResponseDto>> recordPayment(
            @Valid @RequestBody PaymentRequestDto dto,
            Authentication auth,
            HttpServletRequest request) {
        String username = auth.getName();
        String clientIp = request.getRemoteAddr();
        PaymentResponseDto payment = billingService.recordPayment(dto, username, clientIp);
        return new ResponseEntity<>(ApiResponse.success("Payment recorded successfully", payment), HttpStatus.CREATED);
    }
}
