package com.ra.base_spring_boot.repository;

import com.ra.base_spring_boot.model.entity.Schedule;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ScheduleRepository extends JpaRepository<Schedule, Integer> {
    Page<Schedule> findByBus_NameContainingIgnoreCase(String busName, Pageable pageable);

}
