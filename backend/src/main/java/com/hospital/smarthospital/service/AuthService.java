package com.hospital.smarthospital.service;

import com.hospital.smarthospital.dto.auth.ChangePasswordRequest;
import com.hospital.smarthospital.dto.auth.LoginRequest;
import com.hospital.smarthospital.dto.auth.LoginResponse;
import com.hospital.smarthospital.dto.auth.UserProfileDto;

public interface AuthService {
    LoginResponse authenticateUser(LoginRequest loginRequest, String clientIp);
    void changePassword(String username, ChangePasswordRequest request, String clientIp);
    UserProfileDto getCurrentUserProfile(String username);
}
