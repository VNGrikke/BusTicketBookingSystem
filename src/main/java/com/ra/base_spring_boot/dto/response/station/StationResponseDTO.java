package com.ra.base_spring_boot.dto.response.station;


import com.ra.base_spring_boot.model.enums.StationStatus;
import lombok.*;

import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class StationResponseDTO {
    private String name;

    private String image;

    private String wallpaper;

    private String descriptions;

    private String location;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private StationStatus status;
}
