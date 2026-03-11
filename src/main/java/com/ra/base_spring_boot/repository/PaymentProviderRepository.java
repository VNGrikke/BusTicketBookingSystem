package com.ra.base_spring_boot.repository;

import com.ra.base_spring_boot.model.entity.PaymentProvider;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentProviderRepository extends JpaRepository<PaymentProvider, Integer> {}
