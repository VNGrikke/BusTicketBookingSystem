package com.ra.base_spring_boot.dto.request.bus;

import com.ra.base_spring_boot.model.enums.AutoGenerateSeats;
import jakarta.validation.constraints.*;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@Builder
public class CreateBusRequest {
    @NotBlank(message = "Bus name must not be blank!")
    private String name;

    private String descriptions;

    @Size(max = 20, message = "License plate must be less than 20 characters!")
    @NotBlank(message = "License plate must not be blank!")
    private String licensePlate;

    @NotNull(message = "Capacity must not be null!")
    @Min(value = 4, message = "Capacity must be at least 8 seats!")
    @Max(value = 90, message = "Capacity must not exceed 90 seats!")
    private Integer capacity;

    @NotNull(message = "Bus company must not be null!")
    private Integer companyId;

    @NotBlank(message = "Auto generate seats flag must not be blank!")
    private String autoGenerateSeats = AutoGenerateSeats.OFF.name();
}

