package com.ra.base_spring_boot.dto.resp;

import com.ra.base_spring_boot.model.enums.BusCompanyStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BusCompanyResponse {
    private Integer id;
    private String companyName;
    private String image;
    private String descriptions;
    private BusCompanyStatus status;
}
