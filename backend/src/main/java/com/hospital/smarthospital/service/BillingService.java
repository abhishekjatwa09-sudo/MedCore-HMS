package com.hospital.smarthospital.service;

import com.hospital.smarthospital.dto.billing.BillRequestDto;
import com.hospital.smarthospital.dto.billing.BillResponseDto;
import com.hospital.smarthospital.dto.billing.PaymentRequestDto;
import com.hospital.smarthospital.dto.billing.PaymentResponseDto;

import java.time.LocalDate;
import java.util.List;

public interface BillingService {
    BillResponseDto generateBill(BillRequestDto dto, String username, String clientIp);
    BillResponseDto getBillById(Long id);
    BillResponseDto getBillByNumber(String billNumber);
    List<BillResponseDto> getAllBills();
    List<BillResponseDto> getBillsByPatient(Long patientId);
    List<BillResponseDto> filterBills(String status, LocalDate startDate, LocalDate endDate);

    PaymentResponseDto recordPayment(PaymentRequestDto dto, String username, String clientIp);
    List<PaymentResponseDto> getPaymentsByBill(Long billId);
    List<PaymentResponseDto> getAllPayments();
}
