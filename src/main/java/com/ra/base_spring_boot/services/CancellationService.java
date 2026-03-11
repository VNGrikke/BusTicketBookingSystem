package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.request.ticket.cancel.CancelByScheduleRequest;
import com.ra.base_spring_boot.dto.response.ticket.cancel.CancelByScheduleResponse;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.security.principle.AccountPrincipal;

public interface CancellationService {
    ApiResponse<CancelByScheduleResponse> cancelBySchedule(
            CancelByScheduleRequest req, AccountPrincipal principal);
}
