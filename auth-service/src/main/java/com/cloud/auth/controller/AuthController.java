package com.cloud.auth.controller;

import com.cloud.auth.domain.PatientProfile;
import com.cloud.auth.domain.UserAccount;
import com.cloud.auth.dto.ForgotPasswordRequest;
import com.cloud.auth.dto.LoginRequest;
import com.cloud.auth.dto.PatientRequest;
import com.cloud.auth.dto.RegisterRequest;
import com.cloud.auth.service.AuthService;
import com.cloud.common.api.ApiResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/auth/login")
    public ApiResponse<UserAccount> login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/auth/register")
    public ApiResponse<UserAccount> register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/auth/forgot-password")
    public ApiResponse<Void> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        return authService.forgotPassword(request);
    }

    @GetMapping("/users/{id}")
    public ApiResponse<UserAccount> getUser(@PathVariable Long id) {
        return authService.getUser(id);
    }

    @GetMapping("/patients")
    public ApiResponse<List<PatientProfile>> listPatients(@RequestParam Long userId) {
        return authService.listPatients(userId);
    }

    @PostMapping("/patients")
    public ApiResponse<PatientProfile> createPatient(@Valid @RequestBody PatientRequest request) {
        return authService.createPatient(request);
    }

    @PutMapping("/patients/{id}")
    public ApiResponse<PatientProfile> updatePatient(@PathVariable Long id, @Valid @RequestBody PatientRequest request) {
        return authService.updatePatient(id, request);
    }
}
