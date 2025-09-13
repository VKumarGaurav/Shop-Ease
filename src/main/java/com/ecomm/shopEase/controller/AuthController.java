package com.ecomm.shopEase.controller;

import com.ecomm.shopEase.entity.AppUser;
import com.ecomm.shopEase.exceptions.exception.DuplicateRecordException;
import com.ecomm.shopEase.exceptions.exception.ResourceNotFoundException;
import com.ecomm.shopEase.repository.AppUserRepository;
import com.ecomm.shopEase.security.util.JwtUtil;
import com.ecomm.shopEase.utility.Role;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Authentication and AppUser Management.
 * Provides endpoints for registration, login (JWT),
 * and admin-restricted AppUser listing with pagination.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication Controller", description = "APIs for user registration, login, and user management")
public class AuthController {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    /**
     * Registers a new user with role-based assignment.
     * Accessible publicly (no authentication required).
     */
    @PostMapping("/register")
    @Operation(summary = "Register AppUser", description = "Registers a new user with username, password, and role.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "AppUser registered successfully"),
            @ApiResponse(responseCode = "400", description = "Username already exists")
    })
    public ResponseEntity<String> register(
            @Parameter(description = "Unique username") @RequestParam String username,
            @Parameter(description = "Password for authentication") @RequestParam String password,
            @Parameter(description = "Role of the user (CUSTOMER, MASTER, ADMIN)") @RequestParam Role role) {

        if (appUserRepository.findByUsername(username).isPresent()) {
            return ResponseEntity.badRequest().body("Username already exists");
        }

        AppUser user = AppUser.builder()
                .username(username)
                .password(passwordEncoder.encode(password))
                .role(role)
                .build();

        appUserRepository.save(user);
        return ResponseEntity.ok("AppUser registered successfully");
    }

    /**
     * Fetches all registered users in paginated format.
     * Accessible only to ADMIN users.
     */
    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get All AppUsers (Paginated)", description = "Fetches a paginated list of all registered users. Restricted to ADMIN role.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "AppUsers retrieved successfully"),
            @ApiResponse(responseCode = "403", description = "Forbidden - only admins can access")
    })
    public Page<AppUser> getAllUsersPaged(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("username").ascending());
        List<AppUser> users = appUserRepository.findAll();

        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), users.size());
        List<AppUser> pagedList = users.subList(start, end);

        return new PageImpl<>(pagedList, pageable, users.size());
    }

    /**
     * Register a new user with role-based access
     */
    @PostMapping("/register")
    @Operation(summary = "Register a new user", description = "Creates a new user with CUSTOMER, MASTER, or ADMIN role")
    public ResponseEntity<String> register(@RequestParam String username,
                                           @RequestParam String password,
                                           @RequestParam Role role,
                                           HttpServletRequest request) {

        if (appUserRepository.findByUsername(username).isPresent()) {
            throw new DuplicateRecordException("Username already exists: " + username, request.getRequestURI());
        }

        AppUser user = AppUser.builder()
                .username(username)
                .password(passwordEncoder.encode(password))
                .role(role)
                .build();

        appUserRepository.save(user);
        return ResponseEntity.ok("User registered successfully with role: " + role);
    }

    /**
     * Login and generate JWT token
     */
    @PostMapping("/login")
    @Operation(summary = "Login user", description = "Authenticates user and returns JWT token")
    public ResponseEntity<String> login(@RequestParam String username,
                                        @RequestParam String password,
                                        HttpServletRequest request) {
        AppUser user = appUserRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Invalid username: " + username, request.getRequestURI()));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new ResourceNotFoundException("Invalid password for user: " + username, request.getRequestURI());
        }

        String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name());
        return ResponseEntity.ok(token);
    }
}
