package com.ra.base_spring_boot.dto.request.review;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateBusReviewRequest {
    @NotNull(message = "Ticket cannot be null!")
    private Integer ticketId;
    @NotNull(message = "Rating cannot be null!")
    private Integer rating;
    private String  review;
}