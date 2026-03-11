package com.ra.base_spring_boot.dto.resp;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.URL;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BannerResponseDTO {
    private Integer id;

    @NotBlank(message = "Banner URL không được để trống")
    @URL(message = "Banner URL không đúng định dạng")
    @URL
    private String bannerUrl;

    @NotBlank(message = "Vị trí không được để trống")
    private String position;

    @NotNull(message = "Trạng thái không được để trống")
    private Boolean status;
}
