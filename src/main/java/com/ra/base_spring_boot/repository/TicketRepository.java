package com.ra.base_spring_boot.repository;

import com.ra.base_spring_boot.dto.resp.PopularRouteResponseDTO;
import com.ra.base_spring_boot.model.entity.Ticket;
import com.ra.base_spring_boot.model.enums.PaymentStatus;
import com.ra.base_spring_boot.model.enums.TicketStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Integer> {

    @Query("SELECT COUNT(t) > 0 FROM Ticket t " +
            "WHERE t.schedule.id = :scheduleId " +
            "AND t.seat.id = :seatId " +
            "AND t.status = 'BOOKED'")
    boolean existsBookedByScheduleAndSeat(@Param("scheduleId") Integer scheduleId,
                                          @Param("seatId") Integer seatId);
    @Query("SELECT new com.ra.base_spring_boot.dto.resp.PopularRouteResponseDTO(" +
            "r.id, " +
            "r.departureStation.name, " +
            "r.departureStation.location, " +
            "r.arrivalStation.name, " +
            "r.arrivalStation.location, " +
            "COUNT(t.id)) " +
            "FROM Ticket t " +
            "JOIN t.schedule s " +
            "JOIN s.route r " +
            "GROUP BY r.id, r.departureStation.name, r.departureStation.location, r.arrivalStation.name, r.arrivalStation.location " +
            "ORDER BY COUNT(t.id) DESC")
    List<PopularRouteResponseDTO> findPopularRoutes();

    @Query(
            value = """
        SELECT t FROM Ticket t
          JOIN t.schedule s
          JOIN s.route r
          JOIN s.bus b
          JOIN b.company bc
        WHERE
          EXISTS (SELECT 1 FROM Payment p0 WHERE p0.ticket = t)
          AND (:accountId IS NULL OR t.account.id = :accountId)
          AND (:busCompanyId IS NULL OR bc.id = :busCompanyId)
          AND (:ticketStatus IS NULL OR t.status = :ticketStatus)
          AND (
                :paymentStatus IS NULL
                OR (
                    (SELECT p.status
                     FROM Payment p
                     WHERE p.ticket = t
                       AND p.createdAt = (
                           SELECT MAX(p2.createdAt) FROM Payment p2 WHERE p2.ticket = t
                       )
                    ) = :paymentStatus
                )
          )
        """,
            countQuery = """
        SELECT COUNT(t) FROM Ticket t
          JOIN t.schedule s
          JOIN s.route r
          JOIN s.bus b
          JOIN b.company bc
        WHERE
          EXISTS (SELECT 1 FROM Payment p0 WHERE p0.ticket = t)
          AND (:accountId IS NULL OR t.account.id = :accountId)
          AND (:busCompanyId IS NULL OR bc.id = :busCompanyId)
          AND (:ticketStatus IS NULL OR t.status = :ticketStatus)
          AND (
                :paymentStatus IS NULL
                OR (
                    (SELECT p.status
                     FROM Payment p
                     WHERE p.ticket = t
                       AND p.createdAt = (
                           SELECT MAX(p2.createdAt) FROM Payment p2 WHERE p2.ticket = t
                       )
                    ) = :paymentStatus
                )
          )
        """
    )
    Page<Ticket> searchHistory(
            @Param("accountId") Integer accountId,
            @Param("busCompanyId") Integer busCompanyId,
            @Param("ticketStatus") TicketStatus ticketStatus,
            @Param("paymentStatus") PaymentStatus paymentStatus,
            Pageable pageable
    );
}
