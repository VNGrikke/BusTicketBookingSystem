package com.ra.base_spring_boot.dto.request.station;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.springframework.web.multipart.MultipartFile;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@Builder
public class UpdateStationRequest {
    @NotBlank(message = "Station name cannot be empty")
    private String name;

    private String descriptions;
    private String location;

    @JsonIgnore
    private MultipartFile file;

    @JsonIgnore
    private MultipartFile wallPaperFile;
}
