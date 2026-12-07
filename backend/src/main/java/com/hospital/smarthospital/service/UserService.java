package com.hospital.smarthospital.service;

import com.hospital.smarthospital.dto.auth.RegisterUserRequest;
import com.hospital.smarthospital.dto.auth.UserProfileDto;

import java.util.List;

public interface UserService {
    UserProfileDto registerUser(RegisterUserRequest request, String adminUsername, String clientIp);
    List<UserProfileDto> getAllUsers();
    UserProfileDto getUserById(Long id);
    UserProfileDto toggleUserStatus(Long id, String adminUsername, String clientIp);
}
