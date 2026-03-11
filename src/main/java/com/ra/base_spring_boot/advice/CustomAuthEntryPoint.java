package com.ra.base_spring_boot.advice;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ra.base_spring_boot.dto.resp.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

// handle exception from filter
@Component
public class CustomAuthEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException {

        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

        ApiResponse<Object> apiResponse = new ApiResponse<>();
        apiResponse.setSuccess(false);
        apiResponse.setMessage("Token không hợp lệ hoặc đã bị thu hồi");
        apiResponse.setData(null);
        apiResponse.setErrors(List.of(Map.of("message", authException.getMessage())));
        apiResponse.setTimestamp(LocalDateTime.now());

        new ObjectMapper().writeValue(response.getWriter(), apiResponse);
    }
}
