package com.ra.base_spring_boot.controller;

import com.ra.base_spring_boot.dto.resp.ApiResponse;
import com.ra.base_spring_boot.dto.resp.TicketHistoryDTO;
import com.ra.base_spring_boot.dto.resp.page.PaginationDTO;
import com.ra.base_spring_boot.dto.resp.page.PaginationResponse;
import com.ra.base_spring_boot.model.enums.PaymentStatus;
import com.ra.base_spring_boot.model.enums.RoleName;
import com.ra.base_spring_boot.model.enums.TicketStatus;
import com.ra.base_spring_boot.security.principle.AccountPrincipal;
import com.ra.base_spring_boot.service.TicketHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketHistoryController {

    private final TicketHistoryService ticketHistoryService;

    @GetMapping("/history")
    public ApiResponse<PaginationResponse<TicketHistoryDTO>> getHistory(
            @AuthenticationPrincipal AccountPrincipal principal,
            @RequestParam(required = false) Integer busCompanyId,
            @RequestParam(required = false) TicketStatus ticketStatus,     // BOOKED / CANCELED
            @RequestParam(required = false) PaymentStatus paymentStatus,   // PENDING / COMPLETED / FAILED
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt,desc") String sort
    ) {
        // Scope theo role:
        // - ADMIN: xem toàn hệ thống => accountIdOrNull = null
        // - USER  : chỉ vé của mình   => accountIdOrNull = principal.getId()
        Integer accountIdOrNull = principal.hasRole(RoleName.ROLE_ADMIN) ? null : principal.getId();

        Page<TicketHistoryDTO> result = ticketHistoryService.getHistory(
                accountIdOrNull, busCompanyId, ticketStatus, paymentStatus, page, size, sort
        );

        PaginationResponse<TicketHistoryDTO> body = new PaginationResponse<>();
        body.setItems(result.getContent());
        body.setPagination(new PaginationDTO(
                result.getNumber(),
                result.getSize(),
                result.getTotalPages(),
                result.getTotalElements(),
                null
        ));

        return ApiResponse.success(body, "Lấy lịch sử vé thành công");
    }
}