package com.ra.base_spring_boot.repository;

import com.ra.base_spring_boot.model.entity.Bus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface BusRepository extends JpaRepository<Bus, Integer>, JpaSpecificationExecutor<Bus> {
}

