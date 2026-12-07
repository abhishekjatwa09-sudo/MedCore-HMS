package com.hospital.smarthospital.controller;

import com.hospital.smarthospital.dto.auth.ChangePasswordRequest;
import com.hospital.smarthospital.dto.auth.LoginRequest;
import com.hospital.smarthospital.dto.auth.LoginResponse;
import com.hospital.smarthospital.dto.auth.UserProfileDto;
import com.hospital.smarthospital.dto.common.ApiResponse;
import com.hospital.smarthospital.service.AuditLogService;
import com.hospital.smarthospital.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private AuditLogService auditLogService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest loginRequest, HttpServletRequest request) {
        String clientIp = request.getRemoteAddr();
        LoginResponse response = authService.authenticateUser(loginRequest, clientIp);
        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }

    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<Void>> changePassword(@Valid @RequestBody ChangePasswordRequest changePasswordRequest,
                                                            HttpServletRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        String clientIp = request.getRemoteAddr();

        authService.changePassword(username, changePasswordRequest, clientIp);
        return ResponseEntity.ok(ApiResponse.success("Password changed successfully", null));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserProfileDto>> getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        UserProfileDto profile = authService.getCurrentUserProfile(username);
        return ResponseEntity.ok(ApiResponse.success("User profile retrieved", profile));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(HttpServletRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            auditLogService.logAction(
                    null,
                    auth.getName(),
                    auth.getAuthorities().isEmpty() ? "UNKNOWN" : auth.getAuthorities().iterator().next().getAuthority(),
                    "LOGOUT",
                    "AUTH",
                    auth.getName(),
                    "User logged out",
                    request.getRemoteAddr()
            );
        }
        return ResponseEntity.ok(ApiResponse.success("Logged out successfully", null));
    }
}
