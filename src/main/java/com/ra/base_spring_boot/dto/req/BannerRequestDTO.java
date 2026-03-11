package com.ra.base_spring_boot.dto.req;

import lombok.*;
import org.springframework.web.multipart.MultipartFile;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BannerRequestDTO {
    @NotNull(message = "Ảnh banner không được để trống")
    private MultipartFile image;

    @NotBlank(message = "Vị trí không được để trống")
    private String position;

    private Boolean status = true;
}