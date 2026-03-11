package com.ra.base_spring_boot.dto.request.banner;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.web.multipart.MultipartFile;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@Builder
public class CreateBannerRequest {
    private MultipartFile image;

    @NotBlank(message = "The position must not be left empty.")
    private String position;
}
