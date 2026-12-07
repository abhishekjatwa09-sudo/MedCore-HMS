package com.hospital.smarthospital.controller;

import com.hospital.smarthospital.dto.auth.RegisterUserRequest;
import com.hospital.smarthospital.dto.auth.UserProfileDto;
import com.hospital.smarthospital.dto.common.ApiResponse;
import com.hospital.smarthospital.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<UserProfileDto>>> getAllUsers() {
        List<UserProfileDto> users = userService.getAllUsers();
        return ResponseEntity.ok(ApiResponse.success("Users retrieved successfully", users));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserProfileDto>> getUserById(@PathVariable Long id) {
        UserProfileDto user = userService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.success("User retrieved successfully", user));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<UserProfileDto>> createUser(@Valid @RequestBody RegisterUserRequest request,
                                                                  Authentication auth,
                                                                  HttpServletRequest httpRequest) {
        String adminUsername = auth.getName();
        String clientIp = httpRequest.getRemoteAddr();
        UserProfileDto createdUser = userService.registerUser(request, adminUsername, clientIp);
        return new ResponseEntity<>(ApiResponse.success("User created successfully", createdUser), HttpStatus.CREATED);
    }

    @PutMapping("/{id}/toggle-status")
    public ResponseEntity<ApiResponse<UserProfileDto>> toggleUserStatus(@PathVariable Long id,
                                                                        Authentication auth,
                                                                        HttpServletRequest httpRequest) {
        String adminUsername = auth.getName();
        String clientIp = httpRequest.getRemoteAddr();
        UserProfileDto updatedUser = userService.toggleUserStatus(id, adminUsername, clientIp);
        return ResponseEntity.ok(ApiResponse.success("User status updated successfully", updatedUser));
    }
}
