package com.ra.base_spring_boot.dto.response.reviewResponse;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class ReviewResponse {
    private Integer id;
    private int rating;
    private String review;
    private String reviewerName;
    private LocalDateTime createdAt;
}
