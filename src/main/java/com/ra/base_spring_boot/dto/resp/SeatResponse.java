package com.ra.base_spring_boot.dto.resp;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SeatResponse {
    private Integer id;
    private Integer busId;
    private String seatNumberName;
    private String seatType;         // enum name
    private String status;           // enum name
    private Double priceForSeatType;
}