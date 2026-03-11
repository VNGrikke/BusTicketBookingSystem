package com.ra.base_spring_boot.model.entity;

import com.ra.base_spring_boot.model.BaseObject;
import com.ra.base_spring_boot.model.enums.RouteStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(
        name = "route",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_route_departure_arrival",
                columnNames = {"departure_station_id", "arrival_station_id"}
        )
)
@Getter
@Setter
@NoArgsConstructor
public class Route extends BaseObject {

    @Column(name = "price", nullable = false)
    private Double price; // giá ở đây là giá niêm yết cho lộ tuyến còn giá ghế là giá nhà xe quy định


    @Column(name = "duration", nullable = false)
    private Integer duration;

    @Column(name = "distance", nullable = false)
    private Integer distance;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RouteStatus status;

    @ManyToOne(optional = false)
    @JoinColumn(name = "departure_station_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_route_departure_station"))
    private Station departureStation;

    @ManyToOne( optional = false)
    @JoinColumn(name = "arrival_station_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_route_arrival_station"))
    private Station arrivalStation;

    @OneToMany(mappedBy = "route", orphanRemoval = false)
    private Set<Schedule> schedules = new HashSet<>();
}
