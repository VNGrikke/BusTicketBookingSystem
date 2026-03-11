package com.ra.base_spring_boot.model.entity;

import com.ra.base_spring_boot.model.BaseObject;
import com.ra.base_spring_boot.model.enums.CancellationPolicyStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "cancellation_policy", uniqueConstraints = {
        @UniqueConstraint(name = "uk_policy_name", columnNames = "name")
})
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class CancellationPolicy extends BaseObject {
    @Column(nullable = false, unique = true)
    private String name;

    @Lob
    private String descriptions;

    @Column(name = "cancellation_time_limit", nullable = false)
    private Integer cancelTimeLimitMinutes; // minutes

    @Column(name = "refund_percentage", nullable = false)
    private Integer refundPercentage; // 0..100

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CancellationPolicyStatus status; // ENABLED/DISABLED


    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // optional for scheduling effectiveness
    private LocalDateTime validFrom; // bắt đầu có hiệu lực default = now
    private LocalDateTime validTo; // null = vô hạn defaul khi mới tạo


    // soft delete
    private LocalDateTime deletedAt;
}
