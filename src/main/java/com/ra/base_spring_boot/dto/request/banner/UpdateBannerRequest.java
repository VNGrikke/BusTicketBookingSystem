package com.ra.base_spring_boot.dto.request.banner;

import lombok.*;
import org.springframework.web.multipart.MultipartFile;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@Builder
public class UpdateBannerRequest {
    private MultipartFile image;
    private String position;
}
