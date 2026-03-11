package com.ra.base_spring_boot.service;

import com.ra.base_spring_boot.dto.resp.TicketHistoryDTO;
import com.ra.base_spring_boot.model.enums.PaymentStatus;
import com.ra.base_spring_boot.model.enums.TicketStatus;
import org.springframework.data.domain.Page;

public interface TicketHistoryService {
    Page<TicketHistoryDTO> getHistory(
            Integer accountIdOrNull,    // USER: principal id; ADMIN: null
            Integer busCompanyId,
            TicketStatus ticketStatus,
            PaymentStatus paymentStatus,
            int page,
            int size,
            String sort
    );
}