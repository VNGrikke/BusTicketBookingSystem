package com.ra.base_spring_boot.dto.response.seat;

import com.ra.base_spring_boot.model.enums.SeatStatus;
import com.ra.base_spring_boot.model.enums.SeatType;
import lombok.*;

import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@Builder
public class SeatResponseDTO {
    private Integer id;
    private String seatNumberName;
    private SeatType seatType;
    private SeatStatus status;
    private Double priceForSeatType;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Integer busId;
    private String busName;
}
