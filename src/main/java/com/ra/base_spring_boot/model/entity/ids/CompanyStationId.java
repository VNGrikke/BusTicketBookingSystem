package com.ra.base_spring_boot.model.entity.ids;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class CompanyStationId implements Serializable {
    @Column(name = "company_id", nullable = false)
    private Integer companyId;

    @Column(name = "station_id", nullable = false)
    private Integer stationId;
}
