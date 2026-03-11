package com.ra.base_spring_boot.repository.ticket;

import com.ra.base_spring_boot.model.entity.TicketCancellation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketCancellationRepo extends JpaRepository<TicketCancellation,Integer> {
}
