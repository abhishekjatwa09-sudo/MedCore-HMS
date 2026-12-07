package com.hospital.smarthospital.service.impl;

import com.hospital.smarthospital.dto.auth.RegisterUserRequest;
import com.hospital.smarthospital.dto.auth.UserProfileDto;
import com.hospital.smarthospital.entity.Role;
import com.hospital.smarthospital.entity.User;
import com.hospital.smarthospital.exception.BadRequestException;
import com.hospital.smarthospital.exception.ResourceNotFoundException;
import com.hospital.smarthospital.repository.RoleRepository;
import com.hospital.smarthospital.repository.UserRepository;
import com.hospital.smarthospital.service.AuditLogService;
import com.hospital.smarthospital.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuditLogService auditLogService;

    @Override
    @Transactional
    public UserProfileDto registerUser(RegisterUserRequest request, String adminUsername, String clientIp) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BadRequestException("Username is already taken: " + request.getUsername());
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email is already registered: " + request.getEmail());
        }

        Role role = roleRepository.findByName(request.getRoleName())
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + request.getRoleName()));

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setFullName(request.getFullName());
        user.setPhone(request.getPhone());
        user.setRole(role);
        user.setActive(true);

        User savedUser = userRepository.save(user);

        auditLogService.logAction(
                null,
                adminUsername,
                "ROLE_ADMIN",
                "CREATE_USER",
                "USER_MANAGEMENT",
                savedUser.getUsername(),
                "Created new user with role " + role.getName(),
                clientIp
        );

        return mapToDto(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserProfileDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileDto getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return mapToDto(user);
    }

    @Override
    @Transactional
    public UserProfileDto toggleUserStatus(Long id, String adminUsername, String clientIp) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        user.setActive(!user.isActive());
        User updatedUser = userRepository.save(user);

        auditLogService.logAction(
                null,
                adminUsername,
                "ROLE_ADMIN",
                "TOGGLE_USER_STATUS",
                "USER_MANAGEMENT",
                user.getUsername(),
                "Toggled user active state to: " + user.isActive(),
                clientIp
        );

        return mapToDto(updatedUser);
    }

    private UserProfileDto mapToDto(User user) {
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
