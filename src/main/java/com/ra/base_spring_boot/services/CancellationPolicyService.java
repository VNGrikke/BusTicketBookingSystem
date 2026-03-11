package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.request.policy.CreateCancellationPolicyRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.dto.response.policy.CancellationPolicyDTO;
import com.ra.base_spring_boot.model.enums.CancellationPolicyStatus;

public interface CancellationPolicyService {
    ApiResponse<CancellationPolicyDTO> createPolicy(CreateCancellationPolicyRequest req);
    ApiResponse<Void>deletePolicy(Integer id);
    ApiResponse<PaginationResponse<CancellationPolicyDTO>> listPolicies(
            int page, int size, String sort, String keyword, CancellationPolicyStatus status
    );
}
