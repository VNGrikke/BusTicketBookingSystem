package com.ra.base_spring_boot.dto.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TicketResponseDTO {
    private Integer ticketId;
    private String status;
    private Double price;

    // Tuyến
    private Integer routeId;
    private String departureStation;
    private String arrivalStation;

    // Xe/Ghế
    private Integer busId;
    private String busName;
    private String licensePlate;
    private Integer seatId;
    private String seatNumberName;
    private String seatType;

    // Người đặt
    private Integer accountId;
    private String customerName;
}
