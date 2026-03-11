package com.ra.base_spring_boot.dto.response.ticket.hold;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
public class BookingHoldResponseDTO {
    private List<HoldResponseDTO> holds;
}