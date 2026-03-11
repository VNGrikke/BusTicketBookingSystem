package com.ra.base_spring_boot.model.entity.weeks;

import com.ra.base_spring_boot.model.entity.BusCompany;
import com.ra.base_spring_boot.model.entity.Station;
import com.ra.base_spring_boot.model.entity.ids.CompanyStationId;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "company_station")
@Getter
@Setter
@NoArgsConstructor
public class CompanyStation {

    @EmbeddedId
    private CompanyStationId id;

    @ManyToOne(optional = false)
    @MapsId("companyId")
    @JoinColumn(name = "company_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_companystation_company"))
    private BusCompany company;

    @ManyToOne(optional = false)
    @MapsId("stationId")
    @JoinColumn(name = "station_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_companystation_station"))
    private Station station;
}