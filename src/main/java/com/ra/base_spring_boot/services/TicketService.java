package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.request.ticket.hold.BookingTicketRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.ticket.hold.BookingHoldResponseDTO;
import com.ra.base_spring_boot.security.principle.AccountPrincipal;

public interface TicketService {
    ApiResponse<BookingHoldResponseDTO> book(BookingTicketRequest req, AccountPrincipal principal);
}
