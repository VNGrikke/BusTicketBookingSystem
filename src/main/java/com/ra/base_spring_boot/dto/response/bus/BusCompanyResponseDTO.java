package com.ra.base_spring_boot.dto.response.bus;

import com.ra.base_spring_boot.model.enums.BusCompanyStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BusCompanyResponseDTO {
    private Integer id;
    private String companyName;
    private String image;
    private String descriptions;
    private BusCompanyStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
