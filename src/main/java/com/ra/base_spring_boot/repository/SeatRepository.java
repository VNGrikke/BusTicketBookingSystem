package com.ra.base_spring_boot.repository;

import com.ra.base_spring_boot.model.entity.Seat;
import com.ra.base_spring_boot.model.enums.SeatStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface SeatRepository extends JpaRepository<Seat, Integer> {
    Page<Seat> findByBus_Id(Integer busId, Pageable pageable);

    Page<Seat> findByBus_IdAndStatus(Integer busId, SeatStatus status, Pageable pageable);

    boolean existsByBus_IdAndSeatNumberName(Integer busId, String seatNumberName);

    List<Seat> findByBus_IdAndSeatNumberNameIn(Integer busId, Collection<String> codes);

    Optional<Seat> findByIdAndBus_Id(Integer id, Integer busId);

    long countByBus_Id(Integer busId);
}
