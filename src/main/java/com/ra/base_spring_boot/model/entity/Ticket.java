package com.ra.base_spring_boot.model.entity;


import com.ra.base_spring_boot.model.BaseObject;
import com.ra.base_spring_boot.model.enums.SeatType;
import com.ra.base_spring_boot.model.enums.TicketStatus;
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
        name = "ticket",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_ticket_schedule_seat", columnNames = {"schedule_id", "seat_id"})
        }
)
@Getter
@Setter
@NoArgsConstructor
public class Ticket extends BaseObject {


    @ManyToOne(optional = false)
    @JoinColumn(name = "account_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_ticket_account"))
    private Account account;

    @Column(name = "departure_time", nullable = false)
    private LocalDateTime departureTime;

    @Column(name = "arrival_time", nullable = false)
    private LocalDateTime arrivalTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "seat_type", nullable = false)
    private SeatType seatType;

    @Column(name = "price", nullable = false)
    private Double price;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private TicketStatus status;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;


    @OneToMany(mappedBy = "ticket", orphanRemoval = false)
    private Set<Payment> payments = new HashSet<>();

    @ManyToOne(optional = false)
    @JoinColumn(name = "schedule_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_ticket_schedule"))
    private Schedule schedule;

    @ManyToOne(optional = false)
    @JoinColumn(name = "seat_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_ticket_seat"))
    private Seat seat;
    @OneToOne(mappedBy = "ticket", cascade = CascadeType.ALL, orphanRemoval = true)
    private TicketCancellation cancellation;


    @OneToMany(mappedBy = "ticket")
    private Set<BookingOrderItem> orderItems = new HashSet<>();

}
