package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.request.account.CreateAccountRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.account.AccountResponseDTO;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.model.enums.AccountStatus;
import com.ra.base_spring_boot.security.principle.AccountPrincipal;

import java.util.List;

public interface AccountService {
    ApiResponse<AccountResponseDTO> createAccount(CreateAccountRequest request);
    ApiResponse<AccountResponseDTO> changeRole(Integer id, List<String> roleNames);

    ApiResponse<AccountResponseDTO> updateStatus(Integer id, AccountStatus request, AccountPrincipal principal);

    ApiResponse<PaginationResponse<AccountResponseDTO>> listUsers(int page, int size, String sort, String keyword);
}
