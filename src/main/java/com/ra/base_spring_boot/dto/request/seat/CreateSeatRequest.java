package com.ra.base_spring_boot.dto.request.seat;

import com.ra.base_spring_boot.model.enums.SeatStatus;
import com.ra.base_spring_boot.model.enums.SeatType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@Builder
public class CreateSeatRequest {

    @NotBlank(message = "Seat number must not be empty")
    @Size(max = 20, message = "Seat number max length is 20")
    private String seatNumberName;

    @NotBlank(message = "Seat type must not be empty")
    private String seatType;

    @NotNull(message = "Price for seat type is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    private Double priceForSeatType;
}
