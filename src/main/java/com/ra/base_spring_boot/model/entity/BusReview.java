package com.ra.base_spring_boot.model.entity;

import com.ra.base_spring_boot.model.BaseObject;
import com.ra.base_spring_boot.model.enums.BusReviewStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "bus_review"
)
@Getter
@Setter
@NoArgsConstructor
public class BusReview extends BaseObject {

    @ManyToOne(optional = false)
    @JoinColumn(name = "account_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_review_account"))
    private Account account;

    @ManyToOne(optional = false)
    @JoinColumn(name = "bus_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_review_bus"))
    private Bus bus;

    @ManyToOne(optional = false)
    @JoinColumn(name = "ticket_id", nullable = false, foreignKey = @ForeignKey(name = "fk_review_ticket"))
    private Ticket ticket;

    @Column(name = "rating", nullable = false)
    private Integer rating;    // 1–5 (validate ở DTO/service)

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BusReviewStatus status;

    @Lob
    @Column(name = "review")
    private String review;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
