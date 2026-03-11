package com.ra.base_spring_boot.dto.response.order;

import com.ra.base_spring_boot.dto.response.ticket.pay.InvoiceDTO;
import com.ra.base_spring_boot.model.enums.OrderStatus;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BookingOrderResponseDTO {
    private Integer id;
    private String orderCode;
    private OrderStatus status;
    private Double totalAmount;
    private LocalDateTime createdAt;
    private InvoiceDTO invoice;
}
