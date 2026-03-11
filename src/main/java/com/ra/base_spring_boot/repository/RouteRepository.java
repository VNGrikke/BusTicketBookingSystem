package com.ra.base_spring_boot.repository;

import com.ra.base_spring_boot.model.entity.Route;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RouteRepository extends JpaRepository<Route, Integer>, JpaSpecificationExecutor<Route> {
    Page<Route> findByDepartureStation_NameContainingIgnoreCaseOrArrivalStation_NameContainingIgnoreCase(
            String departureSearch, String arrivalSearch, Pageable pageable
    );
}
