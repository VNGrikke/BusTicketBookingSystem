package com.ra.base_spring_boot.model.entity;

import com.ra.base_spring_boot.model.BaseObject;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "ticket_hold",
        uniqueConstraints = @UniqueConstraint(name = "uk_hold_schedule_seat", columnNames = {"schedule_id", "seat_id"}))
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class TicketHold extends BaseObject { // lưu trữ thời gian giữ vé
    @ManyToOne(optional = false)
    @JoinColumn(name = "schedule_id")
    private Schedule schedule;
    @ManyToOne(optional = false)
    @JoinColumn(name = "seat_id")
    private Seat seat;
    @ManyToOne(optional = false)
    @JoinColumn(name = "account_id")
    private Account account;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;
    @CreationTimestamp
    private LocalDateTime createdAt;
}

