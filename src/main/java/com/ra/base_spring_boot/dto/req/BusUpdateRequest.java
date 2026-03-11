package com.ra.base_spring_boot.dto.req;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BusUpdateRequest {
    @NotBlank
    private String name;

    private String descriptions;

    @NotBlank
    @Size(max = 50)
    private String licensePlate;

    @NotNull
    @Min(1)
    private Integer capacity;

    @NotNull
    private Integer companyId;
}

