package com.ra.base_spring_boot.repository;

import com.ra.base_spring_boot.model.entity.BusReview;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BusReviewRepo extends JpaRepository<BusReview, Integer> {
    Page<BusReview> findByBus_Id(Integer busId, Pageable pageable);
    Optional<BusReview> findByBus_IdAndAccount_Id(Integer busId, Integer accountId);
}
