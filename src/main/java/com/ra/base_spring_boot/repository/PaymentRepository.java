package com.ra.base_spring_boot.repository;

import com.ra.base_spring_boot.model.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Integer> {
    Optional<Payment> findTopByTicket_IdOrderByCreatedAtDesc(Integer ticketId);
}
