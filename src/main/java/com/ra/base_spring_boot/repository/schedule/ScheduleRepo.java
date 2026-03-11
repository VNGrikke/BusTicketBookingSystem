package com.ra.base_spring_boot.repository.schedule;

import com.ra.base_spring_boot.dto.response.schedule.ExportScheduleRow;
import com.ra.base_spring_boot.model.entity.Schedule;
import com.ra.base_spring_boot.model.enums.RouteStatus;
import com.ra.base_spring_boot.model.enums.ScheduleStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ScheduleRepo extends JpaRepository<Schedule,Integer> {
    @Query("""
      select (count(s) > 0) from Schedule s
      where s.bus.id = :busId
        and s.status in :activeStatuses
        and (:departure < s.arrivalTime and :arrival > s.departureTime)
    """)
    boolean existsOverlap(Integer busId,
                          LocalDateTime departure,
                          LocalDateTime arrival,
                          Collection<ScheduleStatus> activeStatuses); //check trùng lịch

    @Query("""
                select new com.ra.base_spring_boot.dto.response.schedule.ExportScheduleRow(
                    concat(ds.name, ' \u2192 ', ar.name),
                    c.companyName,
                    s.departureTime
                )
                from Schedule s
                join s.route r
                join r.departureStation ds
                join r.arrivalStation ar
                join s.bus b
                join b.company c
                where s.departureTime between :from and :to
                order by s.departureTime asc
            """)
    List<ExportScheduleRow> findExportRows(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );


    @Query("select s from Schedule s where s.id=:id and s.status='OPEN'")
    Optional<Schedule> findOpenById(@Param("id") Integer id);
    @Query("SELECT s FROM Schedule s " +
            "WHERE (:kw IS NULL OR " +
            "LOWER(s.route.departureStation.name) LIKE :kw OR " +
            "LOWER(s.route.arrivalStation.name) LIKE :kw OR " +
            "LOWER(s.bus.company.companyName) LIKE :kw) ")
    Page<Schedule> findByKeyword(@Param("kw") String kw, Pageable pageable);

    @Query("SELECT s FROM Schedule s " +
            "WHERE s.status = :status " +
            "AND (:kw IS NULL OR " +
            "LOWER(s.route.departureStation.name) LIKE :kw OR " +
            "LOWER(s.route.arrivalStation.name) LIKE :kw OR " +
            "LOWER(s.bus.company.companyName) LIKE :kw)")
    Page<Schedule> findByStatusAndKeyword(@Param("status") ScheduleStatus status,
                                          @Param("kw") String kw,
                                          Pageable pageable);

    @Query("SELECT s FROM Schedule s " +
            "WHERE s.status IN :statuses " +
            "AND (:kw IS NULL OR " +
            "LOWER(s.route.departureStation.name) LIKE :kw OR " +
            "LOWER(s.route.arrivalStation.name) LIKE :kw OR " +
            "LOWER(s.bus.company.companyName) LIKE :kw)")
    Page<Schedule> findByStatusesAndKeyword(@Param("statuses") List<ScheduleStatus> statuses,
                                            @Param("kw") String kw,
                                            Pageable pageable);

    @Query("""
      select (count(s) > 0) from Schedule s
      where s.bus.id = :busId
        and s.id <> :scheduleId
        and s.status in :activeStatuses
        and (:departure < s.arrivalTime and :arrival > s.departureTime)
    """)
    boolean existsOverlapExcluding(Integer scheduleId,
                                   Integer busId,
                                   LocalDateTime departure,
                                   LocalDateTime arrival,
                                   Collection<ScheduleStatus> activeStatuses);

    @Query("""
   select s from Schedule s
   join s.route r
   where r.departureStation.id = :fromStationId
     and r.arrivalStation.id = :toStationId
     and s.status = 'OPEN'
     and s.departureTime >= :from
     and s.departureTime < :to
""")
    Page<Schedule> searchOpenByStationsAndDate(@Param("fromStationId") Integer fromStationId,
                                               @Param("toStationId") Integer toStationId,
                                               @Param("from") LocalDateTime from,
                                               @Param("to") LocalDateTime to,
                                               Pageable pageable);


}
