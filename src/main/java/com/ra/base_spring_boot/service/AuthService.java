package com.ra.base_spring_boot.service;

import com.ra.base_spring_boot.dto.req.LoginRequest;
import com.ra.base_spring_boot.dto.req.RegisterRequest;
import com.ra.base_spring_boot.dto.resp.ApiResponse;
import com.ra.base_spring_boot.dto.resp.DisplayAccountDTO;

import java.util.Map;

public interface AuthService {
    ApiResponse<DisplayAccountDTO> register(RegisterRequest request);
    ApiResponse<Map<String, String>> login(LoginRequest request);
    ApiResponse<String> logout(String token);

    ApiResponse<Object> sendResetPasswordToken(String email);
    ApiResponse<Object> resetPassword(String token, String newPassword);
}
