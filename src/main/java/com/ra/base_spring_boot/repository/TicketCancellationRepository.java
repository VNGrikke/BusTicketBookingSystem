package com.ra.base_spring_boot.repository;

import com.ra.base_spring_boot.model.entity.TicketCancellation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Optional;

public interface TicketCancellationRepository extends JpaRepository<TicketCancellation, Integer> {
    Optional<TicketCancellation> findByTicket_Id(Integer ticketId);
    boolean existsByCanceledBy_IdAndTicket_Seat_IdAndTicket_Schedule_IdAndCanceledAtAfter(
            Integer accountId, Integer seatId, Integer scheduleId, LocalDateTime afterTime);
}
