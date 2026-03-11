package com.ra.base_spring_boot.repository.payment;

import com.ra.base_spring_boot.model.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Set;

public interface PaymentRepo extends JpaRepository<Payment, Integer> {
    @Query("select p from Payment p where p.ticket.id = :ticketId")
    List<Payment> findByTicketId(Integer ticketId);

    @Query("""
        select p from Payment p
         where p.order.id in :orderIds
    """)
    List<Payment> findByOrderIds(Set<Integer> orderIds);
}
