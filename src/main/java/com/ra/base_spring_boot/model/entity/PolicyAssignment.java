package com.ra.base_spring_boot.model.entity;

import com.ra.base_spring_boot.model.BaseObject;
import com.ra.base_spring_boot.model.enums.PolicyScope;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "policy_assignment",
        uniqueConstraints = {
                @UniqueConstraint(name="uk_scope_target_active", columnNames = {"scope","target_id","active"})
        })
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class PolicyAssignment extends BaseObject {
    @ManyToOne(optional = false)
    @JoinColumn(name = "policy_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_assgn_policy"))
    private CancellationPolicy policy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PolicyScope scope; // GLOBAL/COMPANY/ROUTE/SCHEDULE

    @Column(name = "target_id") // null khi GLOBAL
    private Integer targetId;

    @Column(nullable = false)
    private boolean active = true;

    private LocalDateTime deletedAt;  // soft delete for assignment
}

