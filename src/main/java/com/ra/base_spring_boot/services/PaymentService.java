package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.request.ticket.pay.CreatePaymentByScheduleRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.ticket.pay.CreatePaymentByScheduleResponse;
import com.ra.base_spring_boot.security.principle.AccountPrincipal;

public interface PaymentService {
    ApiResponse<CreatePaymentByScheduleResponse> createPaymentBySchedule(
            CreatePaymentByScheduleRequest req, AccountPrincipal principal);

}
