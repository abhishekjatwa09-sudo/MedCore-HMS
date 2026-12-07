package com.hospital.smarthospital.repository;

import com.hospital.smarthospital.entity.Bill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface BillRepository extends JpaRepository<Bill, Long> {
    Optional<Bill> findByBillNumber(String billNumber);
    List<Bill> findByPatientIdOrderByBillDateDesc(Long patientId);
    List<Bill> findByPaymentStatusOrderByBillDateDesc(String paymentStatus);

    @Query("SELECT b FROM Bill b WHERE " +
           "(:status IS NULL OR b.paymentStatus = :status) AND " +
           "(:startDate IS NULL OR b.billDate >= :startDate) AND " +
           "(:endDate IS NULL OR b.billDate <= :endDate) " +
           "ORDER BY b.billDate DESC")
    List<Bill> filterBills(
            @Param("status") String status,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("SELECT COALESCE(SUM(b.totalAmount), 0) FROM Bill b")
    BigDecimal getTotalBilledRevenue();

    @Query("SELECT COALESCE(SUM(b.paidAmount), 0) FROM Bill b")
    BigDecimal getTotalCollectedRevenue();

    @Query("SELECT COALESCE(SUM(b.remainingBalance), 0) FROM Bill b")
    BigDecimal getTotalPendingPayments();

    @Query("SELECT MONTH(b.billDate), COALESCE(SUM(b.paidAmount), 0) FROM Bill b WHERE YEAR(b.billDate) = :year GROUP BY MONTH(b.billDate)")
    List<Object[]> getMonthlyRevenueForYear(@Param("year") int year);

    @Query("SELECT b.paymentStatus, COUNT(b) FROM Bill b GROUP BY b.paymentStatus")
    List<Object[]> countBillsByPaymentStatus();
}
