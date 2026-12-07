package com.hospital.smarthospital.service;

import com.hospital.smarthospital.dto.notification.NotificationDto;

import java.util.List;

public interface NotificationService {
    void createNotification(Long userId, Long patientId, String type, String title, String message);
    List<NotificationDto> getRecentNotifications();
    List<NotificationDto> getUserNotifications(Long userId);
    void markAsRead(Long id);
    void markAllAsRead();
    long getUnreadCount();
}
