package com.ra.base_spring_boot.controller;

import com.ra.base_spring_boot.dto.req.CancellationPolicyUpsertRequest;
import com.ra.base_spring_boot.dto.resp.ApiResponse;
import com.ra.base_spring_boot.model.entity.CancellationPolicy;
import com.ra.base_spring_boot.service.CancellationPolicyService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/cancellation-policies")
@RequiredArgsConstructor
public class CancellationPolicyController {

    private final CancellationPolicyService cancellationPolicyService;

    @PostMapping("/upsert")
    @Operation(summary = "Create cancellation policy")
    public ApiResponse<CancellationPolicy> upsert(@RequestBody CancellationPolicyUpsertRequest req) {
        CancellationPolicy policy = cancellationPolicyService.upsertPolicy(req);
        return ApiResponse.success(policy, "Lưu/chỉnh sửa chính sách hủy thành công");
    }
}
