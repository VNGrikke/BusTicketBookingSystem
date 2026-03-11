package com.ra.base_spring_boot.repository.station;

import com.ra.base_spring_boot.model.entity.Station;
import com.ra.base_spring_boot.model.enums.StationStatus;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StationRepo extends JpaRepository<Station,Integer> {

    boolean existsByName(String name);

    boolean existsByNameAndIdNot( String name, Integer id);


    Page<Station> findByNameContainingIgnoreCase(String name, Pageable pageable);

    Page<Station> findByStatus(StationStatus status, Pageable pageable);

    Page<Station> findByNameContainingIgnoreCaseAndStatus(String name, StationStatus status, Pageable pageable);

}
