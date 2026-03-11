package com.ra.base_spring_boot.dto.response.ticket.pay;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class CashNoteDTO {
    private String note;
}