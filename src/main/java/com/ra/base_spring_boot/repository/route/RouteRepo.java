package com.ra.base_spring_boot.repository.route;

import com.ra.base_spring_boot.model.entity.Route;
import com.ra.base_spring_boot.model.enums.RouteStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface RouteRepo extends JpaRepository<Route, Integer> {

    @EntityGraph(attributePaths = {"departureStation", "arrivalStation"})
    Page<Route> findAll(Pageable pageable); // chỉ là cảnh báo ghi đè, không vấn đề

    @EntityGraph(attributePaths = {"departureStation", "arrivalStation"})
    Page<Route> findByStatus(RouteStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"departureStation", "arrivalStation"})
    @Query("""
        SELECT r FROM Route r
        WHERE LOWER(r.departureStation.name) LIKE LOWER(CONCAT('%', :kw, '%'))
           OR LOWER(r.arrivalStation.name)   LIKE LOWER(CONCAT('%', :kw, '%'))
        """)
    Page<Route> searchByStation(@Param("kw") String keyword, Pageable pageable);

    @EntityGraph(attributePaths = {"departureStation", "arrivalStation"})
    @Query("""
        SELECT r FROM Route r
        WHERE (LOWER(r.departureStation.name) LIKE LOWER(CONCAT('%', :kw, '%'))
            OR LOWER(r.arrivalStation.name)   LIKE LOWER(CONCAT('%', :kw, '%')))
          AND r.status = :status
        """)
    Page<Route> searchByStationAndStatus(@Param("kw") String keyword,
                                         @Param("status") RouteStatus status,
                                         Pageable pageable);

    @EntityGraph(attributePaths = {"departureStation", "arrivalStation"})
    @Query("SELECT r FROM Route r WHERE r.id = :id")
    Optional<Route> findByIdWithStations(@Param("id") Integer id);


    boolean existsByDepartureStationIdAndArrivalStationId(Integer departureId, Integer arrivalId);

    boolean existsByDepartureStation_IdAndArrivalStation_IdAndIdNot(
            Integer departureId, Integer arrivalId, Integer excludeId);

}
