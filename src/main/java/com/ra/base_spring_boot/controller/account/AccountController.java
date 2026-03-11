package com.ra.base_spring_boot.controller.account;

import com.ra.base_spring_boot.dto.request.account.CreateAccountRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.account.AccountResponseDTO;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.model.enums.AccountStatus;
import com.ra.base_spring_boot.security.principle.AccountPrincipal;
import com.ra.base_spring_boot.services.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
@Tag(name = "Account (admin)")
public class AccountController {
    private final AccountService accountService;

    @Operation(summary = "List accounts (admin)")
    @GetMapping
    public ApiResponse<PaginationResponse<AccountResponseDTO>> listUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "asc") String sort,
            @RequestParam(required = false) String keyword
    ) {
        return accountService.listUsers(page, size, sort, keyword);
    }


    @Operation(summary = "Create new account (admin)")
    @PostMapping("/create")
    public ApiResponse<AccountResponseDTO> createAccount(
            @Valid @RequestBody CreateAccountRequest request
    ) {
        return accountService.createAccount(request);
    }


    @PutMapping("/{id}/roles")
    @Operation(summary = "Authorization - change account status (admin)")
    public ApiResponse<AccountResponseDTO> changeRole(
            @PathVariable Integer id,
            @RequestBody List<String> roleNames
    ) {
        return accountService.changeRole(id, roleNames);
    }


    @Operation(summary = "Lock account (admin)")
    @PatchMapping("/{id}/lock")
    public ApiResponse<AccountResponseDTO> lock(
            @PathVariable Integer id,
            @AuthenticationPrincipal AccountPrincipal principal
    ) {
        return accountService.updateStatus(id, AccountStatus.BLOCKED, principal);
    }


    @Operation(summary = "Unlock account (admin)")
    @PatchMapping("/{id}/unlock")
    public ApiResponse<AccountResponseDTO> unlock(
            @PathVariable Integer id,
            @AuthenticationPrincipal AccountPrincipal principal
    ) {
        return accountService.updateStatus(id, AccountStatus.ACTIVE, principal);
    }

}
