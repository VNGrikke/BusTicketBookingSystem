package com.ra.base_spring_boot.dto.response.ticket.pay;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class ReservedSeatDTO {
    private Integer holdId;
    private Integer seatId;
    private String  seatNumber;
    private Double  price;
}