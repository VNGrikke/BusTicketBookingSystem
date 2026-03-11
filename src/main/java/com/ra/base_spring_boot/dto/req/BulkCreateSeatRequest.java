package com.ra.base_spring_boot.dto.req;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class BulkCreateSeatRequest {
    @NotEmpty
    private List<CreateSeatRequest> seats;
}