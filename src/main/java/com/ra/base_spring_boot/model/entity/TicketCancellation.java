package com.ra.base_spring_boot.model.entity;


import com.ra.base_spring_boot.model.BaseObject;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "ticket_cancellation")
@Getter
@Setter
@NoArgsConstructor
public class TicketCancellation extends BaseObject {

    @OneToOne(optional = false)
    @JoinColumn(name = "ticket_id", nullable = false, unique = true,
            foreignKey = @ForeignKey(name = "fk_ticketcancellation_ticket"))
    private Ticket ticket;

    @ManyToOne(optional = false)
    @JoinColumn(name = "canceled_by", nullable = false,
            foreignKey = @ForeignKey(name = "fk_ticketcancellation_account"))
    private Account canceledBy;

    @Lob
    @Column(name = "reason", nullable = false)
    private String reason;

    @Column(name = "refund_amount", nullable = false)
    private Double refundAmount;

    @CreationTimestamp
    @Column(name = "canceled_at", updatable = false)
    private LocalDateTime canceledAt;


}
