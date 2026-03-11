package com.ra.base_spring_boot.dto.req;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateReviewRequest {
    @NotNull
    private Integer busId;

    @Min(1)
    @Max(5)
    private int rating;

    private String review;
}
