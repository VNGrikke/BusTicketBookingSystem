package com.ra.base_spring_boot.controller.booking;


import com.ra.base_spring_boot.dto.request.ticket.pay.ConfirmCashPaymentRequest;
import com.ra.base_spring_boot.dto.request.ticket.pay.CreatePaymentByScheduleRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.ticket.pay.CreatePaymentByScheduleResponse;
import com.ra.base_spring_boot.security.principle.AccountPrincipal;
import com.ra.base_spring_boot.services.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Tag(name = "Payment")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    @Operation(summary = "Pay to ticket")
    public ApiResponse<CreatePaymentByScheduleResponse> createBySchedule(
            @RequestBody @Valid CreatePaymentByScheduleRequest req,
            @AuthenticationPrincipal AccountPrincipal principal
    ) {
        return paymentService.createPaymentBySchedule(req, principal);
    }

}