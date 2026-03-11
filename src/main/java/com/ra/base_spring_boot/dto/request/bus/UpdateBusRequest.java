package com.ra.base_spring_boot.dto.request.bus;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@Builder
public class UpdateBusRequest {

    @Size(max = 255, message = "Bus name must be less than 255 characters!")
    private String name;

    private String descriptions;

    @Size(max = 20, message = "License plate must be less than 20 characters!")
    private String licensePlate;

    @Min(value = 4, message = "Capacity must be at least 4 seats!")
    @Max(value = 90, message = "Capacity must not exceed 90 seats!")
    private Integer capacity;

    private Integer companyId;

    @Pattern(regexp = "ON|OFF", message = "autoGenerateSeats must be ON or OFF")
    private String autoGenerateSeats; // null = giữ behavior hiện tại; ON = autogen, OFF = không gen
}
