package com.ra.base_spring_boot.dto.request.ticket.pay;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ConfirmCashPaymentRequest {
    private Integer scheduleId;
}
