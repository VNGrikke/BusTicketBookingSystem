package com.ra.base_spring_boot.model.entity;

import com.ra.base_spring_boot.model.BaseObject;
import com.ra.base_spring_boot.model.enums.PaymentMethod;
import com.ra.base_spring_boot.model.enums.PaymentStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "payment"
)
@Getter
@Setter
@NoArgsConstructor
public class Payment extends BaseObject {

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false)
    private PaymentMethod paymentMethod;

    @Column(name = "amount", nullable = false)
    private Double amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private PaymentStatus status;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;


    @ManyToOne(optional = false)
    @JoinColumn(name = "payment_provider_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_payment_provider"))
    private PaymentProvider paymentProvider;

    @ManyToOne(optional = false)
    @JoinColumn(name = "account_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_payment_account"))
    private Account account;

    @ManyToOne
    @JoinColumn(name="ticket_id", foreignKey=@ForeignKey(name="fk_payment_ticket"))
    private Ticket ticket; // nullable khi thanh toán theo Order

    @ManyToOne
    @JoinColumn(name = "order_id", foreignKey = @ForeignKey(name = "fk_payment_order"))
    private BookingOrder order;

}
