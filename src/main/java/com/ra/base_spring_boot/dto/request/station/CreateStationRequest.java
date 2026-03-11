package com.ra.base_spring_boot.dto.request.station;

import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.springframework.web.multipart.MultipartFile;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@Builder
public class CreateStationRequest {

    @NotBlank(message = "Station name cannot be empty")
    private String name;

    private MultipartFile file;

    private MultipartFile wallPaperFile;

    @NotBlank(message = "Description cannot be empty")
    private String descriptions;

    @NotBlank(message = "Location cannot be empty")
    private String location;

}
