package com.ra.base_spring_boot.dto.response.ticket.pay;

import com.ra.base_spring_boot.model.enums.PaymentStatus;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class PaymentSummaryDTO {
    private Integer paymentId;
    private String  paymentCode;
    private PaymentStatus status;      // ONLINE: COMPLETED, CASH: PENDING
    private Double  totalAmount;
    private Integer providerId;        // null nếu CASH
    private Integer orderId;
    private String  orderCode;
}