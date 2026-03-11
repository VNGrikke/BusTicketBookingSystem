package com.ra.base_spring_boot.model.entity;

import com.ra.base_spring_boot.model.BaseObject;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "ticket_snapshot",
        uniqueConstraints = @UniqueConstraint(name="uk_ticket_snapshot_ticket", columnNames = "ticket_id"))
@Getter
@Setter
@NoArgsConstructor
public class TicketSnapshot extends BaseObject {

    @OneToOne(optional = false)
    @JoinColumn(name = "ticket_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_snap_ticket"))
    private Ticket ticket;

    @Column(name = "route_id_snapshot", nullable = false, updatable = false)
    private Integer routeIdSnapshot;

    @Column(name = "company_id_snapshot", nullable = false, updatable = false)
    private Integer companyIdSnapshot;

    @Column(name = "bus_id_snapshot", nullable = false, updatable = false)
    private Integer busIdSnapshot;

    @Column(name = "seat_number_snapshot", length = 20, nullable = false, updatable = false)
    private String seatNumberSnapshot;

    @Column(name = "departure_station_id_snapshot", nullable = false, updatable = false)
    private Integer departureStationIdSnapshot;

    @Column(name = "arrival_station_id_snapshot", nullable = false, updatable = false)
    private Integer arrivalStationIdSnapshot;

    @Column(name = "price_snapshot", nullable = false, updatable = false)
    private Double priceSnapshot;

}
