package com.ra.base_spring_boot.dto.req;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BusCompanyRequest {

    @NotBlank(message = "Tên nhà xe không được để trống")
    private String companyName;

    @NotBlank(message = "Hình ảnh không được để trống")
    private String image;

    private String descriptions;
}
