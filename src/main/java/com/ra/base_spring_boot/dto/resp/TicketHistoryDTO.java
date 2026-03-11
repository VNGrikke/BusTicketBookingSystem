package com.ra.base_spring_boot.dto.resp;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TicketHistoryDTO {
    // Ticket
    private Integer ticketId;
    private LocalDateTime createdAt;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private String seatLabel;
    private String seatType;
    private Double price;
    private String ticketStatus;

    // Company + Route
    private Integer busCompanyId;
    private String busCompanyName;
    private String departureStation;
    private String arrivalStation;

    // Payment
    private String paymentStatus;
    private String paymentMethod;
    private String providerName;
    private Double amount;
    private LocalDateTime paidAt;

    // Cancellation (if canceled)
    private String cancelReason;
    private Double refundAmount;
    private LocalDateTime canceledAt;

    // Booker (always show)
    private String bookerName;
    private String bookerEmail;
}