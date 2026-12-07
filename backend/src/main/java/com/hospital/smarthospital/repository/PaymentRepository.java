package com.hospital.smarthospital.repository;

import com.hospital.smarthospital.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByReceiptNumber(String receiptNumber);
    List<Payment> findByBillIdOrderByPaymentDateDesc(Long billId);
    List<Payment> findByPaymentMethod(String paymentMethod);
}
