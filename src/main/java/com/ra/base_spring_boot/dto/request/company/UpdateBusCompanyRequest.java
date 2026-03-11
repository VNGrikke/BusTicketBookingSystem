package com.ra.base_spring_boot.dto.request.company;

import lombok.*;
import org.springframework.web.multipart.MultipartFile;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@Builder
public class UpdateBusCompanyRequest {
    private String companyName;
    private String descriptions;
    private MultipartFile image;
}
