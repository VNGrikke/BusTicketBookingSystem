package com.ra.base_spring_boot.dto.response.ticket.pay;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class InvoiceLineDTO {
    private Integer ticketId;
    private String  description;     // "Ghế 12A — Tuyến HN→HCM — 08:00 30/08/2025"
    private Double  unitPrice;
    private Integer quantity;        // 1
    private Double  amount;          // = unitPrice
}