package com.ra.base_spring_boot.model.entity;

import com.ra.base_spring_boot.model.BaseObject;
import com.ra.base_spring_boot.model.enums.BusImageStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "bus_image")
@Getter
@Setter
@NoArgsConstructor
public class BusImage extends BaseObject {
    @Lob
    @Column(name = "image_url", nullable = false)
    private String imageUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BusImageStatus status;

    @ManyToOne(optional = false)
    @JoinColumn(name = "bus_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_busimage_bus"))
    private Bus bus;
}
