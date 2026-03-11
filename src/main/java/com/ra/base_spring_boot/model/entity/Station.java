package com.ra.base_spring_boot.model.entity;

import com.ra.base_spring_boot.model.BaseObject;
import com.ra.base_spring_boot.model.entity.weeks.CompanyStation;
import com.ra.base_spring_boot.model.enums.StationStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(
        name = "station"
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Station extends BaseObject {

    @Column(name = "name", nullable = false, length = 255, unique = true)
    private String name;

    @Lob
    @Column(name = "image")
    private String image;

    @Lob
    @Column(name = "wallpaper")
    private String wallpaper;

    @Lob
    @Column(name = "descriptions")
    private String descriptions;

    @Column(name = "location", length = 255)
    private String location;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StationStatus status;


    @OneToMany(mappedBy = "departureStation")
    private Set<Route> departures = new HashSet<>();

    @OneToMany(mappedBy = "arrivalStation")

    private Set<Route> arrivals = new HashSet<>();

    @OneToMany(mappedBy = "station")
    private Set<CompanyStation> companies = new HashSet<>();


}
