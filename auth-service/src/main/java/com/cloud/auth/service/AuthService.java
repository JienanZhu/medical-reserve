package com.cloud.auth.service;

import com.cloud.auth.domain.PatientProfile;
import com.cloud.auth.domain.UserAccount;
import com.cloud.auth.dto.ForgotPasswordRequest;
import com.cloud.auth.dto.LoginRequest;
import com.cloud.auth.dto.PatientRequest;
import com.cloud.auth.dto.RegisterRequest;
import com.cloud.auth.repository.PatientProfileRepository;
import com.cloud.auth.repository.UserAccountRepository;
import com.cloud.common.api.ApiResponse;
import com.cloud.common.api.ErrorCode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserAccountRepository userAccountRepository;
    private final PatientProfileRepository patientProfileRepository;
    private final PasswordHasher passwordHasher;

    public AuthService(UserAccountRepository userAccountRepository,
                       PatientProfileRepository patientProfileRepository,
                       PasswordHasher passwordHasher) {
        this.userAccountRepository = userAccountRepository;
        this.patientProfileRepository = patientProfileRepository;
        this.passwordHasher = passwordHasher;
    }

    public ApiResponse<UserAccount> login(LoginRequest request) {
        Optional<UserAccount> userOptional = userAccountRepository.findByUsername(request.getAccount());
        if (userOptional.isEmpty()) {
            userOptional = userAccountRepository.findByPhone(request.getAccount());
        }
        if (userOptional.isEmpty()) {
            return ApiResponse.fail(ErrorCode.NOT_FOUND.getCode(), "账号不存在");
        }
        UserAccount user = userOptional.get();
        if (!passwordHasher.matches(request.getPassword(), user.getPasswordHash())) {
            return ApiResponse.fail(ErrorCode.UNAUTHORIZED.getCode(), "账号或密码错误");
        }
        return ApiResponse.ok(user);
    }

    @Transactional
    public ApiResponse<UserAccount> register(RegisterRequest request) {
        if (userAccountRepository.findByUsername(request.getUsername()).isPresent()) {
            return ApiResponse.fail(ErrorCode.CONFLICT.getCode(), "用户名已存在");
        }
        if (userAccountRepository.findByPhone(request.getPhone()).isPresent()) {
            return ApiResponse.fail(ErrorCode.CONFLICT.getCode(), "手机号已注册");
        }
        UserAccount user = new UserAccount();
        user.setUsername(request.getUsername());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordHasher.hash(request.getPassword()));
        user.setStatus("ACTIVE");
        user.setCreatedAt(LocalDateTime.now());
        return ApiResponse.ok(userAccountRepository.save(user));
    }

    @Transactional
    public ApiResponse<Void> forgotPassword(ForgotPasswordRequest request) {
        Optional<UserAccount> userOptional = userAccountRepository.findByPhone(request.getPhone());
        if (userOptional.isEmpty()) {
            return ApiResponse.fail(ErrorCode.NOT_FOUND.getCode(), "手机号未注册");
        }
        UserAccount user = userOptional.get();
        user.setPasswordHash(passwordHasher.hash(request.getNewPassword()));
        user.setUpdatedAt(LocalDateTime.now());
        userAccountRepository.save(user);
        return ApiResponse.ok(null);
    }

    public ApiResponse<List<PatientProfile>> listPatients(Long userId) {
        return ApiResponse.ok(patientProfileRepository.findByUserId(userId));
    }

    public ApiResponse<UserAccount> getUser(Long id) {
        return userAccountRepository.findById(id)
                .map(ApiResponse::ok)
                .orElseGet(() -> ApiResponse.fail(ErrorCode.NOT_FOUND.getCode(), "用户不存在"));
    }

    @Transactional
    public ApiResponse<PatientProfile> createPatient(PatientRequest request) {
        PatientProfile profile = new PatientProfile();
        profile.setUserId(request.getUserId());
        profile.setName(request.getName());
        profile.setIdCard(request.getIdCard());
        profile.setGender(request.getGender());
        profile.setBirthday(request.getBirthday());
        profile.setPhone(request.getPhone());
        profile.setRelationship(request.getRelationship());
        profile.setCreatedAt(LocalDateTime.now());
        return ApiResponse.ok(patientProfileRepository.save(profile));
    }

    @Transactional
    public ApiResponse<PatientProfile> updatePatient(Long id, PatientRequest request) {
        Optional<PatientProfile> existing = patientProfileRepository.findById(id);
        if (existing.isEmpty()) {
            return ApiResponse.fail(ErrorCode.NOT_FOUND.getCode(), "就诊人不存在");
        }
        PatientProfile profile = existing.get();
        profile.setName(request.getName());
        profile.setIdCard(request.getIdCard());
        profile.setGender(request.getGender());
        profile.setBirthday(request.getBirthday());
        profile.setPhone(request.getPhone());
        profile.setRelationship(request.getRelationship());
        profile.setUpdatedAt(LocalDateTime.now());
        return ApiResponse.ok(patientProfileRepository.save(profile));
    }
}
