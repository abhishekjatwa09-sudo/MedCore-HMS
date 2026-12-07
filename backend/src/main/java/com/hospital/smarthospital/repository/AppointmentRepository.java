package com.hospital.smarthospital.repository;

import com.hospital.smarthospital.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    Optional<Appointment> findByAppointmentNumber(String appointmentNumber);

    boolean existsByDoctorIdAndAppointmentDateAndAppointmentTimeAndStatusNot(
            Long doctorId, LocalDate appointmentDate, LocalTime appointmentTime, String excludedStatus);

    List<Appointment> findByPatientIdOrderByAppointmentDateDescAppointmentTimeDesc(Long patientId);

    List<Appointment> findByDoctorIdOrderByAppointmentDateDescAppointmentTimeDesc(Long doctorId);

    List<Appointment> findByDepartmentIdOrderByAppointmentDateDesc(Long departmentId);

    List<Appointment> findByAppointmentDateOrderByAppointmentTimeAsc(LocalDate appointmentDate);

    List<Appointment> findByStatusOrderByAppointmentDateDesc(String status);

    long countByStatus(String status);

    long countByAppointmentDate(LocalDate appointmentDate);

    @Query("SELECT a FROM Appointment a WHERE " +
           "(:doctorId IS NULL OR a.doctor.id = :doctorId) AND " +
           "(:departmentId IS NULL OR a.department.id = :departmentId) AND " +
           "(:status IS NULL OR a.status = :status) AND " +
           "(:date IS NULL OR a.appointmentDate = :date) " +
           "ORDER BY a.appointmentDate DESC, a.appointmentTime ASC")
    List<Appointment> filterAppointments(
            @Param("doctorId") Long doctorId,
            @Param("departmentId") Long departmentId,
            @Param("status") String status,
            @Param("date") LocalDate date);

    @Query("SELECT a.department.name, COUNT(a) FROM Appointment a GROUP BY a.department.name")
    List<Object[]> countAppointmentsByDepartment();

    @Query("SELECT a.doctor.fullName, COUNT(a) FROM Appointment a GROUP BY a.doctor.fullName")
    List<Object[]> countAppointmentsByDoctor();

    @Query("SELECT MONTH(a.appointmentDate), COUNT(a) FROM Appointment a WHERE YEAR(a.appointmentDate) = :year GROUP BY MONTH(a.appointmentDate)")
    List<Object[]> countAppointmentsByMonthForYear(@Param("year") int year);
}
