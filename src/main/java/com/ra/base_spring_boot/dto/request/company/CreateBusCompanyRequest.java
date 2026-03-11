package com.ra.base_spring_boot.dto.request.company;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
public class CreateBusCompanyRequest {
    @NotBlank(message = "Company name cannot be blank!")
    private String companyName;

    @NotBlank(message = "Description cannot be blank!")
    private String descriptions;

    private MultipartFile image;

}
