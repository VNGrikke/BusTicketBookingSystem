package com.ra.base_spring_boot.controller;

import com.ra.base_spring_boot.dto.resp.ApiResponse;
import com.ra.base_spring_boot.dto.resp.account.DisplayAccountDTO;
import com.ra.base_spring_boot.dto.resp.page.PagedResultDTO;
import com.ra.base_spring_boot.dto.req.CreateAccountRequest;
import com.ra.base_spring_boot.model.enums.AccountStatus;
import com.ra.base_spring_boot.model.enums.RoleName;
import com.ra.base_spring_boot.security.principle.AccountPrincipal;
import com.ra.base_spring_boot.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;


    @Operation(summary = "Lấy danh sách tài khoản (phân trang)")
    @GetMapping
    public ApiResponse<PagedResultDTO<DisplayAccountDTO>> listUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal AccountPrincipal principal
    ) {
        return accountService.listUsers(page, size,principal);
    }

    @Operation(summary = "Tạo tài khoản mới")
    @PostMapping
    public ApiResponse<DisplayAccountDTO> createAccount(
            @Valid @RequestBody CreateAccountRequest request,
            @AuthenticationPrincipal AccountPrincipal principal
    ) {
        return accountService.createAccount(request, principal);
    }

    @Operation(summary = "Cập nhật trạng thái tài khoản")
    @PatchMapping("/{id}/status")
    public ApiResponse<DisplayAccountDTO> updateStatus(
            @PathVariable Integer id,
            @RequestParam AccountStatus status,
            @AuthenticationPrincipal AccountPrincipal principal
    ) {
        return accountService.updateStatus(id, status, principal);
    }
    @PutMapping("/{id}/roles")
    public ApiResponse<DisplayAccountDTO> changeRole(
            @PathVariable Integer id,
            @RequestBody List<RoleName> roleNames,
            @AuthenticationPrincipal AccountPrincipal principal
    ) {
        return accountService.changeRole(id, roleNames, principal);
    }
}
