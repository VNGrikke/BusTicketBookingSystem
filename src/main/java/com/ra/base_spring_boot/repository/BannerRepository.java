package com.ra.base_spring_boot.repository;

import com.ra.base_spring_boot.model.entity.Banner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public interface BannerRepository extends JpaRepository<Banner, Integer> {
    List<Banner> findByStatusTrue();
    Page<Banner> findByPositionContainingIgnoreCase(String keyword, Pageable pageable);
}
