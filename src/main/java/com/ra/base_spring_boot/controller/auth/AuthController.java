package com.ra.base_spring_boot.controller.auth;


import com.ra.base_spring_boot.dto.request.auth.ActivateAccountRequest;
import com.ra.base_spring_boot.dto.request.auth.LoginRequest;
import com.ra.base_spring_boot.dto.request.auth.RegisterRequest;
import com.ra.base_spring_boot.dto.request.auth.ResetPasswordRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.account.AccountResponseDTO;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.services.auth.AccountActivationService;
import com.ra.base_spring_boot.services.auth.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Auth")
public class AuthController {

    private final AuthService authService;
    private final AccountActivationService accountActivationService;

    @Operation(summary = "Register a new account")
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AccountResponseDTO>> register(
            @Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @Operation(summary = "Login")
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<Map<String, String>>> login(
            @Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @Operation(summary = "Logout")
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<String>> logout(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (StringUtils.hasText(token) && token.startsWith("Bearer ")) {
            token = token.substring(7);
        } else {
            throw new HttpBadRequest("Token not found in header");
        }

        return ResponseEntity.ok(authService.logout(token));
    }

    @Operation(summary = "Forgot password")
    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<Object>> forgotPassword(@RequestParam String email) {
        return ResponseEntity.ok(authService.sendResetPasswordToken(email));
    }

    @Operation(summary = "Reset password")
    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Object>> resetPassword(@RequestBody ResetPasswordRequest request) {
        return ResponseEntity.ok(authService.resetPassword(request.getToken(), request.getNewPassword()));
    }

    @PostMapping("/activate")
    @Operation(summary = "Active account")
    public ResponseEntity<ApiResponse<Object>> activateAccount(
            @RequestBody @Valid ActivateAccountRequest request
    ) {
        ApiResponse<Object> response = authService.activateAccount(request.getEmail(), request.getOtp());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/resend-activation")
    @Operation(summary = "Resent active code")
    public ResponseEntity<ApiResponse<Object>> resendActivation(@RequestParam String email) {
        accountActivationService.resendActivationToken(email);
        return ResponseEntity.ok(ApiResponse.success(null, "New activation code sent to your email!"));
    }



}

