package com.ra.base_spring_boot.dto.response.review;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BusReviewResponseDTO {
    private Integer id;
    private Integer accountId;
    private String  accountName;
    private Integer busId;
    private Integer ticketId;
    private Integer rating;
    private String  review;
    private LocalDateTime createdAt;
}