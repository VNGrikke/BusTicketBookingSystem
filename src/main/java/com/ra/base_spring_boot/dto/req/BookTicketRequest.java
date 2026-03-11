package com.ra.base_spring_boot.dto.req;

import com.ra.base_spring_boot.model.enums.PaymentMethod;
import lombok.Data;

@Data
public class BookTicketRequest {
    private Integer scheduleId;
    private Integer seatId;

    // Nếu muốn tạo Payment PENDING kèm khi đặt vé:
    private PaymentMethod paymentMethod;
    private Integer paymentProviderId;
    private boolean createPendingPayment = false; // true => tạo Payment(status=PENDING)
}
