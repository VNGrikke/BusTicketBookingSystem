package com.ra.base_spring_boot.repository;

import com.ra.base_spring_boot.model.entity.CancellationPolicy;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CancellationPolicyRepository extends JpaRepository<CancellationPolicy, Integer> {
    Optional<CancellationPolicy> findByRoute_Id(Integer routeId);
}
