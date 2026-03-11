package com.ra.base_spring_boot.dto.response.ticketSnapshot;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class PopularCompanyDTO {
    private Long companyId;
    private String companyName;
    private Long ticketCount;
}