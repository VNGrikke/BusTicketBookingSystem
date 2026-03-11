package com.ra.base_spring_boot.model.entity;

import com.ra.base_spring_boot.model.BaseObject;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "booking_order_item",
        uniqueConstraints = @UniqueConstraint(name = "uk_order_ticket", columnNames = {"order_id", "ticket_id"}))
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class BookingOrderItem extends BaseObject {
    @ManyToOne(optional = false)
    @JoinColumn(name = "order_id")
    private BookingOrder order;
    @ManyToOne(optional = false)
    @JoinColumn(name = "ticket_id")
    private Ticket ticket;
    @Column(name = "amount", nullable = false)
    private Double amount;
}