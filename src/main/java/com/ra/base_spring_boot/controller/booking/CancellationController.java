package com.ra.base_spring_boot.controller.booking;


import com.ra.base_spring_boot.dto.request.ticket.cancel.CancelByScheduleRequest;
import com.ra.base_spring_boot.dto.response.ticket.cancel.CancelByScheduleResponse;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.security.principle.AccountPrincipal;
import com.ra.base_spring_boot.services.CancellationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cancellations")
@RequiredArgsConstructor
public class CancellationController {
    private final CancellationService cancellationService;

    @PostMapping
    public ApiResponse<CancelByScheduleResponse> cancelBySchedule(
            @Valid @RequestBody CancelByScheduleRequest req,
            @AuthenticationPrincipal AccountPrincipal principal
    ) {
        return cancellationService.cancelBySchedule(req, principal);
    }
}
