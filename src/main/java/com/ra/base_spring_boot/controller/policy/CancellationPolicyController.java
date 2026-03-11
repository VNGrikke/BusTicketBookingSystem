package com.ra.base_spring_boot.controller.policy;

import com.ra.base_spring_boot.dto.request.policy.CreateCancellationPolicyRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.dto.response.policy.CancellationPolicyDTO;
import com.ra.base_spring_boot.model.enums.CancellationPolicyStatus;
import com.ra.base_spring_boot.services.CancellationPolicyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cancellation-policies")
@RequiredArgsConstructor
@Tag(name = "Cancellation Policy")
public class CancellationPolicyController {

    private final CancellationPolicyService cancellationPolicyService;

    @Operation(summary = "Create new cancellation policy")
    @PostMapping("/create")
    public ResponseEntity<ApiResponse<CancellationPolicyDTO>> createPolicy(
            @Valid @RequestBody CreateCancellationPolicyRequest req
    ) {
        ApiResponse<CancellationPolicyDTO> res = cancellationPolicyService.createPolicy(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(res);
    }
    @Operation(summary = "Delete new cancellation policy")
    @PostMapping("/delete/{id}")
    public ApiResponse<Void> deletePolicy(
            @PathVariable Integer id
    ) {
        return cancellationPolicyService.deletePolicy(id);
    }

    @Operation(summary = "List cancellation policies")
    @GetMapping("/list")
    public ApiResponse<PaginationResponse<CancellationPolicyDTO>> listPolicies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "asc") String sort,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false, defaultValue = "ENABLED") CancellationPolicyStatus status
    ) {
        return cancellationPolicyService.listPolicies(page, size, sort, keyword, status);
    }
}