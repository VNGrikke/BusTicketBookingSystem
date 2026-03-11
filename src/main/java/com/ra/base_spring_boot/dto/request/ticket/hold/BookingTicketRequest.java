package com.ra.base_spring_boot.dto.request.ticket.hold;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class BookingTicketRequest {
    @NotNull(message = "Schedule ID must not be null")
    private Integer scheduleId;

    @NotEmpty(message = "Seat IDs must not be empty")
    private List<@NotNull(message = "Seat ID must not be null") Integer> seatIds; // cùng 1 schedule
}