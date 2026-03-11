package com.ra.base_spring_boot.service.impl;

import com.ra.base_spring_boot.dto.resp.TicketHistoryDTO;
import com.ra.base_spring_boot.model.entity.*;
import com.ra.base_spring_boot.model.enums.PaymentStatus;
import com.ra.base_spring_boot.model.enums.TicketStatus;
import com.ra.base_spring_boot.repository.PaymentRepository;
import com.ra.base_spring_boot.repository.TicketCancellationRepository;
import com.ra.base_spring_boot.repository.TicketRepository;
import com.ra.base_spring_boot.service.TicketHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TicketHistoryServiceImpl implements TicketHistoryService {

    private final TicketRepository ticketRepository;
    private final PaymentRepository paymentRepository;
    private final TicketCancellationRepository ticketCancellationRepository;

    @Override
    public Page<TicketHistoryDTO> getHistory(Integer accountIdOrNull,
                                             Integer busCompanyId,
                                             TicketStatus ticketStatus,
                                             PaymentStatus paymentStatus,
                                             int page, int size, String sort) {

        Sort sortObj = parseSort(sort);
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.max(size, 1), sortObj);

        Page<Ticket> tickets = ticketRepository.searchHistory(
                accountIdOrNull, busCompanyId, ticketStatus, paymentStatus, pageable
        );

        return tickets.map(this::toDTO);
    }

    private Sort parseSort(String sort) {
        if (sort == null || sort.isBlank()) {
            return Sort.by(Sort.Direction.DESC, "createdAt");
        }
        String[] parts = sort.split(",");
        String prop = parts[0].trim();
        Sort.Direction dir = parts.length > 1 && "asc".equalsIgnoreCase(parts[1].trim())
                ? Sort.Direction.ASC : Sort.Direction.DESC;
        return Sort.by(dir, prop);
    }

    private TicketHistoryDTO toDTO(Ticket t) {
        Schedule s = t.getSchedule();
        Route r = s.getRoute();
        Seat seat = t.getSeat();
        Bus bus = seat.getBus();
        BusCompany bc = bus.getCompany();
        Account acc = t.getAccount();

        // latest payment
        Optional<Payment> latestOpt = paymentRepository.findTopByTicket_IdOrderByCreatedAtDesc(t.getId());
        Payment latest = latestOpt.orElse(null);

        // cancellation (if any)
        var cancelOpt = ticketCancellationRepository.findByTicket_Id(t.getId());

        return TicketHistoryDTO.builder()
                // ticket
                .ticketId(t.getId())
                .createdAt(t.getCreatedAt())
                .departureTime(t.getDepartureTime())
                .arrivalTime(t.getArrivalTime())
                .seatLabel(seat.getSeatNumberName())
                .seatType(seat.getSeatType().name())
                .price(t.getPrice())
                .ticketStatus(t.getStatus().name())

                // company + route
                .busCompanyId(bc.getId())
                .busCompanyName(bc.getCompanyName())
                .departureStation(r.getDepartureStation().getName())
                .arrivalStation(r.getArrivalStation().getName())

                // latest payment
                .paymentStatus(latest != null ? latest.getStatus().name() : null)
                .paymentMethod(latest != null ? latest.getPaymentMethod().name() : null)
                .providerName(latest != null ? latest.getPaymentProvider().getProviderName() : null)
                .amount(latest != null ? latest.getAmount() : null)
                .paidAt(latest != null ? latest.getCreatedAt() : null)

                // cancel
                .cancelReason(cancelOpt.map(c -> c.getReason()).orElse(null))
                .refundAmount(cancelOpt.map(c -> c.getRefundAmount()).orElse(null))
                .canceledAt(cancelOpt.map(c -> c.getCanceledAt()).orElse(null))

                // booker
                .bookerName(acc.getLastName() + " " + acc.getFirstName())
                .bookerEmail(acc.getEmail())
                .build();
    }
}