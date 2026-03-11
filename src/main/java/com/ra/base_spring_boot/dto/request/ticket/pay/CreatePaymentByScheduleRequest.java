package com.ra.base_spring_boot.dto.request.ticket.pay;

import com.ra.base_spring_boot.model.enums.PaymentMethod;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class CreatePaymentByScheduleRequest {
    @NotNull(message = "Schedule ID must not be null")
    private Integer scheduleId;

    @NotNull(message = "Payment provider ID must not be null")
    private Integer paymentProviderId;
}