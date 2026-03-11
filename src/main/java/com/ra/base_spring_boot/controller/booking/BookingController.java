package com.ra.base_spring_boot.controller.booking;

import com.ra.base_spring_boot.dto.request.ticket.hold.BookingTicketRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.ticket.hold.BookingHoldResponseDTO;
import com.ra.base_spring_boot.security.principle.AccountPrincipal;
import com.ra.base_spring_boot.services.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/booking")
@RequiredArgsConstructor
@Tag(name = "Booking")
public class BookingController {

    private final TicketService ticketService;

    @PostMapping
    @Operation(summary = "Booking ticket")
    public ResponseEntity<ApiResponse<BookingHoldResponseDTO>> book(@Valid @RequestBody BookingTicketRequest req, @AuthenticationPrincipal AccountPrincipal principal) {
        return ResponseEntity.ok(ticketService.book(req,principal));
    }
}
