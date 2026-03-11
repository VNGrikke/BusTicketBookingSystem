package com.ra.base_spring_boot.dto.resp;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PopularBusCompanyDTO {
    private Integer companyId;
    private String companyName;
    private String image;
    private Long ticketCount;
}

