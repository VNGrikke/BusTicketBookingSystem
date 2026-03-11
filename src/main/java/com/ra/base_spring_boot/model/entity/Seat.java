package com.ra.base_spring_boot.model.entity;

import com.ra.base_spring_boot.model.BaseObject;
import com.ra.base_spring_boot.model.enums.SeatStatus;
import com.ra.base_spring_boot.model.enums.SeatType;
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
        name = "seat",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_seat_bus_seatnumber", columnNames = {"bus_id", "seat_number_name"})
        }
)
@Getter @Setter @NoArgsConstructor
public class Seat extends BaseObject {

    @Column(name = "seat_number_name", nullable = false, length = 20)
    private String seatNumberName;

    @Enumerated(EnumType.STRING)
    @Column(name = "seat_type", nullable = false)
    private SeatType seatType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private SeatStatus status;

    @Column(name = "price_for_seat_type", nullable = false)
    private Double priceForSeatType;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @ManyToOne(optional = false)
    @JoinColumn(name = "bus_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_seat_bus"))
    private Bus bus;

    @OneToMany(mappedBy = "seat", orphanRemoval = false)
    private Set<Ticket> tickets = new HashSet<>();
}
