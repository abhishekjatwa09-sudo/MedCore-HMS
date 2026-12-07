package com.hospital.smarthospital.repository;

import com.hospital.smarthospital.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<Notification> findByPatientIdOrderByCreatedAtDesc(Long patientId);
    List<Notification> findByReadFalseOrderByCreatedAtDesc();
    List<Notification> findTop20ByOrderByCreatedAtDesc();
    long countByReadFalse();
}
