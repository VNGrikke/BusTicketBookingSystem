package com.ra.base_spring_boot.repository.bus;

import com.ra.base_spring_boot.model.entity.Bus;
import com.ra.base_spring_boot.model.enums.BusStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BusRepo extends JpaRepository<Bus,Integer> {
    boolean existsByLicensePlateIgnoreCase(String license);

    boolean existsByCompany_IdAndNameIgnoreCase(Integer id, String name);

    boolean existsByCompany_IdAndNameIgnoreCaseAndIdNot(Integer id, String effectiveName, Integer id1);

    Page<Bus> findByNameContainingIgnoreCaseAndStatus(String trim, BusStatus status, Pageable pageable);

    Page<Bus> findByNameContainingIgnoreCase(String trim, Pageable pageable);

    Page<Bus> findByStatus(BusStatus status, Pageable pageable);
}
