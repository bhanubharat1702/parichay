package com.intellect.parichay.controller;

import com.intellect.parichay.dto.AdminLoginDTO;
import com.intellect.parichay.dto.UserLoginDTO;
import com.intellect.parichay.repository.AdminRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controller for handling authentication requests.
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:4200")
public class AuthController {

    private final AdminRepository adminRepository;

    public AuthController(AdminRepository adminRepository) {
        this.adminRepository = adminRepository;
    }

    /**
     * Authenticates a user based on their email.
     *
     * @param loginRequest The login request containing the user's email.
     * @return ResponseEntity with a success message and email.
     */
    @PostMapping("/login/user")
    public ResponseEntity<?> userLogin(@RequestBody UserLoginDTO loginRequest) {
        String email = loginRequest.getEmail();
        String value = email == null ? "" : email.trim();
        if (value.isEmpty()) value = "guest";
        return ResponseEntity.ok(Map.of("message", "Login successful", "email", value));
    }

    /**
     * Authenticates an admin user.
     *
     * @param loginRequest The login request containing admin username and password.
     * @return ResponseEntity with success message and role if valid, otherwise 401 Unauthorized.
     */
    @PostMapping("/login/admin")
    public ResponseEntity<?> adminLogin(@Valid @RequestBody AdminLoginDTO loginRequest) {
        return adminRepository.findByUsername(loginRequest.getUsername())
                .filter(admin -> admin.getPassword().equals(loginRequest.getPassword()))
                .map(admin -> ResponseEntity.ok(Map.of("message", "Admin login successful", "role", "ADMIN")))
                .orElse(ResponseEntity.status(401).body(Map.of("message", "Invalid credentials")));
    }
}
