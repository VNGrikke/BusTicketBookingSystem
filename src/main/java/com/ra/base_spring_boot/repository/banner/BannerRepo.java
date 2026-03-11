package com.ra.base_spring_boot.repository.banner;

import com.ra.base_spring_boot.model.entity.Banner;
import com.ra.base_spring_boot.model.enums.BannerStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BannerRepo extends JpaRepository<Banner,Integer> {

    boolean existsByPosition(String position);

    boolean existsByPositionAndIdNot(String newPos, Integer id);

    Page<Banner> findByPositionContainingIgnoreCase(String position, Pageable pageable);
    Page<Banner> findByStatus(BannerStatus status, Pageable pageable);
    Page<Banner> findByPositionContainingIgnoreCaseAndStatus(String position, BannerStatus status, Pageable pageable);
}
