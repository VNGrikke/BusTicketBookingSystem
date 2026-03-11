package com.ra.base_spring_boot.repository.seat;

import com.ra.base_spring_boot.model.entity.Seat;
import com.ra.base_spring_boot.model.enums.SeatStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface SeatRepo extends JpaRepository<Seat,Integer> {
    boolean existsByBus_Id(Integer id);

    long countByBus_Id(Integer id);

    @Query(value = """
        SELECT MAX(CAST(SUBSTRING(s.seat_number_name, 2) AS UNSIGNED))
        FROM seat s
        WHERE s.bus_id = :busId AND s.seat_number_name REGEXP '^S[0-9]+'
        """, nativeQuery = true)
    Integer findMaxSNumber(@Param("busId") Integer busId);

    List<Seat> findByBus_Id(Integer busId);


    @EntityGraph(attributePaths = {"bus"})
    Page<Seat> findByBusId(Integer busId, Pageable pageable);

    @EntityGraph(attributePaths = {"bus"})
    Page<Seat> findByBusIdAndStatus(Integer busId, SeatStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"bus"})
    @Query("""
        SELECT s FROM Seat s
        WHERE s.bus.id = :busId
          AND (LOWER(s.seatNumberName) LIKE LOWER(CONCAT('%', :kw, '%'))
               OR LOWER(CAST(s.seatType as string)) LIKE LOWER(CONCAT('%', :kw, '%')))
        """)
    Page<Seat> searchByBusAndKeyword(@Param("busId") Integer busId,
                                     @Param("kw") String keyword,
                                     Pageable pageable);

    @EntityGraph(attributePaths = {"bus"})
    @Query("""
        SELECT s FROM Seat s
        WHERE s.bus.id = :busId
          AND s.status = :status
          AND (LOWER(s.seatNumberName) LIKE LOWER(CONCAT('%', :kw, '%'))
               OR LOWER(CAST(s.seatType as string)) LIKE LOWER(CONCAT('%', :kw, '%')))
        """)
    Page<Seat> searchByBusAndKeywordAndStatus(@Param("busId") Integer busId,
                                              @Param("kw") String keyword,
                                              @Param("status") SeatStatus status,
                                              Pageable pageable);

    long countByBusId(Integer busId);

    @EntityGraph(attributePaths = {"bus"})
    @Query("""
        SELECT s FROM Seat s
        WHERE s.bus.id = :busId
          AND s.status <> :excluded
          AND (LOWER(s.seatNumberName) LIKE LOWER(CONCAT('%', :kw, '%'))
               OR LOWER(CAST(s.seatType as string)) LIKE LOWER(CONCAT('%', :kw, '%')))
        """)
    Page<Seat> searchByBusAndKeywordAndStatusNot(@Param("busId") Integer busId,
                                                 @Param("kw") String keyword,
                                                 @Param("excluded") SeatStatus excluded,
                                                 Pageable pageable);


    @EntityGraph(attributePaths = {"bus"})
    Page<Seat> findByBusIdAndStatusNot(Integer busId, SeatStatus status, Pageable pageable);

    boolean existsByBusIdAndSeatNumberName(Integer busId, String seatNumberName);


    long countByBus_IdAndStatusNot(Integer busId, SeatStatus status); // đếm số ghế != disabled


    @Query("select (count(s)>0) from Seat s where s.id=:seatId and s.bus.id=:busId and s.status <> 'DISABLED'")
    boolean isSeatUsableOnBus(@Param("seatId") Integer seatId, @Param("busId") Integer busId);

    @Query("select s from Seat s where s.id in :ids")
    List<Seat> findAllByIdIn(@Param("ids") Collection<Integer> ids);
}
