package com.ra.base_spring_boot.model.entity;

import com.ra.base_spring_boot.model.BaseObject;
import com.ra.base_spring_boot.model.enums.PaymentProviderStatus;
import com.ra.base_spring_boot.model.enums.ProviderType;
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
@Table(name = "payment_provider")
@Getter
@Setter
@NoArgsConstructor
public class PaymentProvider extends BaseObject {

    @Column(name = "provider_name", nullable = false)
    private String providerName;

    @Enumerated(EnumType.STRING)
    @Column(name = "provider_type", nullable = false)
    private ProviderType providerType;

    @Lob
    @Column(name = "api_endpoint", nullable = false)
    private String apiEndpoint;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private PaymentProviderStatus status;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;


    @OneToMany(mappedBy = "paymentProvider", orphanRemoval = false)
    private Set<Payment> payments = new HashSet<>();
}
