package com.hospital.smarthospital.service.impl;

import com.hospital.smarthospital.dto.auth.ChangePasswordRequest;
import com.hospital.smarthospital.dto.auth.LoginRequest;
import com.hospital.smarthospital.dto.auth.LoginResponse;
import com.hospital.smarthospital.dto.auth.UserProfileDto;
import com.hospital.smarthospital.entity.User;
import com.hospital.smarthospital.exception.BadRequestException;
import com.hospital.smarthospital.exception.ResourceNotFoundException;
import com.hospital.smarthospital.repository.UserRepository;
import com.hospital.smarthospital.security.JwtUtils;
import com.hospital.smarthospital.security.UserDetailsImpl;
import com.hospital.smarthospital.service.AuditLogService;
import com.hospital.smarthospital.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private AuditLogService auditLogService;

    @Override
    @Transactional
    public LoginResponse authenticateUser(LoginRequest loginRequest, String clientIp) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();

        String role = userDetails.getAuthorities().iterator().next().getAuthority();
        String jwt = jwtUtils.generateJwtToken(userDetails, role);

        auditLogService.logAction(
                userDetails.getId(),
                userDetails.getUsername(),
                role,
                "LOGIN",
                "AUTH",
                userDetails.getUsername(),
                "User successfully logged in via credentials",
                clientIp
        );

        return new LoginResponse(
                jwt,
                userDetails.getId(),
                userDetails.getUsername(),
                userDetails.getEmail(),
                userDetails.getFullName(),
                role
        );
    }

    @Override
    @Transactional
    public void changePassword(String username, ChangePasswordRequest request, String clientIp) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new BadRequestException("Current password does not match");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        auditLogService.logAction(
                user.getId(),
                user.getUsername(),
                user.getRole().getName(),
                "CHANGE_PASSWORD",
                "AUTH",
                user.getUsername(),
                "Password changed successfully",
                clientIp
        );
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileDto getCurrentUserProfile(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        return new UserProfileDto(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                user.getPhone(),
                user.getRole().getName(),
                user.isActive()
        );
    }
}
