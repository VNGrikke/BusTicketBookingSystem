package com.ra.base_spring_boot.dto.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateSeatRequest {
    @NotBlank
    @Size(max = 20)
    private String seatNumberName;
    private String seatType;
    private Double priceForSeatType;
}