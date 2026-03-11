package com.ra.base_spring_boot.controller.booking;

import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.order.BookingOrderResponseDTO;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.model.enums.TicketStatus;
import com.ra.base_spring_boot.services.BookingOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "Orders")
public class BookingOrderController {

    private final BookingOrderService bookingOrderService;

    @Operation(summary = "List booking orders")
    @GetMapping
    public ApiResponse<PaginationResponse<BookingOrderResponseDTO>> listOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "asc") String sort,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer companyId,
            @RequestParam(required = false) TicketStatus ticketStatus
    ) {
        return bookingOrderService.listOrders(page, size, sort, keyword, companyId, ticketStatus);
    }
}
