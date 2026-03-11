package com.ra.base_spring_boot.service;

import com.ra.base_spring_boot.dto.req.BookTicketRequest;
import com.ra.base_spring_boot.dto.req.CancelTicketRequest;
import com.ra.base_spring_boot.dto.resp.TicketResponseDTO;
import com.ra.base_spring_boot.model.entity.Account;

public interface BookingService {
    TicketResponseDTO bookTicket(BookTicketRequest request);
    TicketResponseDTO cancelTicket(Integer ticketId, CancelTicketRequest request);
}
