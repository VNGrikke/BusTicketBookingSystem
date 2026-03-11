package com.ra.base_spring_boot.repository.ticket;

import com.ra.base_spring_boot.model.entity.TicketHold;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface TicketHoldRepo extends JpaRepository<TicketHold, Integer> {

    // Có ghế đang được giữ (hold) và còn sống (chưa hết hạn) không?
    @Query("""
        select (count(h) > 0) from TicketHold h
        where h.schedule.id = :schId
          and h.seat.id = :seatId
          and h.expiresAt > :now
    """)
    boolean existsAliveHold(@Param("schId") Integer scheduleId,
                            @Param("seatId") Integer seatId,
                            @Param("now") LocalDateTime now);

    //  Đếm số ghế đang giữ của 1 account trên 1 schedule – để giới hạn spam
    @Query("""
        select count(h) from TicketHold h
        where h.account.id = :accId
          and h.schedule.id = :schId
          and h.expiresAt > :now
    """)
    long countAliveHoldByAccountAndSchedule(@Param("accId") Integer accountId,
                                            @Param("schId") Integer scheduleId,
                                            @Param("now") LocalDateTime now);

    //  Cleanup TTL: xoá hold hết hạn
    @Modifying
    @Query("""
        delete from TicketHold h
        where h.expiresAt <= :now
    """)
    void deleteExpired(@Param("now") LocalDateTime now);

    @Query("""
    select h from TicketHold h
     where h.account.id = :accId
       and h.schedule.id = :schId
       and h.expiresAt > :now
""")
    List<TicketHold> findAliveByAccountAndSchedule(Integer accId, Integer schId, LocalDateTime now);

    @Modifying
    @Query("delete from TicketHold h where h.id in :ids")
    void deleteByIds(Collection<Integer> ids);

}

