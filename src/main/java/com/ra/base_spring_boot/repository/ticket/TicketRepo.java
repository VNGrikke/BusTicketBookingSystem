package com.ra.base_spring_boot.repository.ticket;

import com.ra.base_spring_boot.dto.request.schedule.EmailTarget;
import com.ra.base_spring_boot.model.entity.Ticket;
import com.ra.base_spring_boot.model.enums.TicketStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface TicketRepo extends JpaRepository<Ticket, Integer> {
    Ticket findTicketBySeat_Id(Integer seatId);
    @Query("select (count(t)>0) from Ticket t where t.schedule.id=:sid and t.seat.id=:seatId and t.status='PAID'")
    boolean existsPaid(@Param("sid") Integer scheduleId, @Param("seatId") Integer seatId);

    @Query("""
 select t from Ticket t
  where t.account.id = :accountId
    and t.schedule.id = :scheduleId
""")
    List<Ticket> findByAccountAndScheduleForCancel(Integer accountId, Integer scheduleId);

    // vé thuộc user, thuộc bus, và đã hoàn thành chuyến
    @Query("""
        select count(t) > 0
        from Ticket t
        where t.id = :ticketId
          and t.account.id = :accountId
          and t.schedule.bus.id = :busId
          and t.status = :status
        """)
    boolean existsCompletedRideOfUserOnBus(
            @Param("ticketId") Integer ticketId,
            @Param("accountId") Integer accountId,
            @Param("busId") Integer busId,
            @Param("status") TicketStatus status
    );

    @Query("""
        select (count(t) > 0) from Ticket t
        where t.status in :statuses
          and t.schedule.route.id = :routeId
          and t.schedule.departureTime <= :now
          and t.schedule.arrivalTime  >  :now
    """)
    boolean existsOngoingOnRoute(@Param("routeId") Integer routeId,
                                 @Param("statuses") Collection<TicketStatus> statuses,
                                 @Param("now") LocalDateTime now);

    @Query("""
        select (count(t) > 0) from Ticket t
        where t.status in :statuses
          and t.schedule.route.id = :routeId
          and t.schedule.departureTime between :start and :end
    """)
    boolean existsValidTicketsDepartingSoonOnRoute(@Param("routeId") Integer routeId,
                                                   @Param("statuses") Collection<TicketStatus> statuses,
                                                   @Param("start") LocalDateTime start,
                                                   @Param("end") LocalDateTime end);


    boolean existsBySchedule_IdAndStatusIn(Integer scheduleId, Collection<TicketStatus> statuses);

    long countBySchedule_IdAndStatusIn(Integer scheduleId, Collection<TicketStatus> statuses);

    @Query("""
        select (count(t) > 0) from Ticket t
        where t.schedule.id = :scheduleId
          and t.status = com.ra.base_spring_boot.model.enums.TicketStatus.PAID
          and t.schedule.departureTime <= :now
          and t.schedule.arrivalTime  >  :now
    """)
    boolean existsOngoingOnSchedule(Integer scheduleId, LocalDateTime now);

    @Query("""
        select distinct new com.ra.base_spring_boot.dto.request.schedule.EmailTarget(t.account.email, t.account.lastName)
        from Ticket t
        where t.schedule.id = :scheduleId
          and t.status = com.ra.base_spring_boot.model.enums.TicketStatus.PAID
          and t.schedule.departureTime > :now
    """)
    List<EmailTarget> findPaidRecipientsForFutureDeparture(Integer scheduleId, LocalDateTime now);
}
