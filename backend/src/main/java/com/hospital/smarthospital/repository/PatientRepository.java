package com.hospital.smarthospital.repository;

import com.hospital.smarthospital.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {
    Optional<Patient> findByPatientRegNo(String patientRegNo);
    Optional<Patient> findByPhone(String phone);
    boolean existsByPatientRegNo(String patientRegNo);
    boolean existsByPhone(String phone);
    boolean existsByPhoneAndIdNot(String phone, Long id);

    @Query("SELECT p FROM Patient p WHERE LOWER(p.fullName) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "OR p.phone LIKE CONCAT('%', :query, '%') " +
           "OR LOWER(p.patientRegNo) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "OR LOWER(p.email) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Patient> searchPatients(@Param("query") String query);

    @Query("SELECT COUNT(p) FROM Patient p WHERE MONTH(p.createdAt) = :month AND YEAR(p.createdAt) = :year")
    long countRegistrationsByMonthAndYear(@Param("month") int month, @Param("year") int year);
}
