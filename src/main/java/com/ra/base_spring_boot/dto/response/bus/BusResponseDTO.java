package com.ra.base_spring_boot.dto.response.bus;

import com.ra.base_spring_boot.model.enums.BusStatus;
import lombok.*;

import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@Builder
public class BusResponseDTO {
    private Integer id;
    private String name;
    private String companyName;
    private String descriptions;
    private String licensePlate;
    private Integer capacity;
    private BusStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
