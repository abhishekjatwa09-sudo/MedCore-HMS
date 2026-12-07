package com.hospital.smarthospital.service.impl;

import com.hospital.smarthospital.dto.notification.NotificationDto;
import com.hospital.smarthospital.entity.Notification;
import com.hospital.smarthospital.entity.Patient;
import com.hospital.smarthospital.entity.User;
import com.hospital.smarthospital.exception.ResourceNotFoundException;
import com.hospital.smarthospital.repository.NotificationRepository;
import com.hospital.smarthospital.repository.PatientRepository;
import com.hospital.smarthospital.repository.UserRepository;
import com.hospital.smarthospital.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class NotificationServiceImpl implements NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Override
    @Transactional
    public void createNotification(Long userId, Long patientId, String type, String title, String message) {
        Notification notif = new Notification();
        if (userId != null) {
            User user = userRepository.findById(userId).orElse(null);
            notif.setUser(user);
        }
        if (patientId != null) {
            Patient patient = patientRepository.findById(patientId).orElse(null);
            notif.setPatient(patient);
        }
        notif.setType(type);
        notif.setTitle(title);
        notif.setMessage(message);
        notif.setRead(false);

        notificationRepository.save(notif);
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationDto> getRecentNotifications() {
        return notificationRepository.findTop20ByOrderByCreatedAtDesc().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationDto> getUserNotifications(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void markAsRead(Long id) {
        Notification notif = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found: " + id));
        notif.setRead(true);
        notificationRepository.save(notif);
    }

    @Override
    @Transactional
    public void markAllAsRead() {
        List<Notification> unread = notificationRepository.findByReadFalseOrderByCreatedAtDesc();
        for (Notification n : unread) {
            n.setRead(true);
        }
        notificationRepository.saveAll(unread);
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadCount() {
        return notificationRepository.countByReadFalse();
    }

    private NotificationDto mapToDto(Notification n) {
        return new NotificationDto(
                n.getId(),
                n.getUser() != null ? n.getUser().getId() : null,
                n.getPatient() != null ? n.getPatient().getId() : null,
                n.getType(),
                n.getTitle(),
                n.getMessage(),
                n.isRead(),
                n.getCreatedAt()
        );
    }
}
