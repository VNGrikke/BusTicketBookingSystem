package com.ra.base_spring_boot.repository.policy;

import com.ra.base_spring_boot.model.entity.CancellationPolicy;
import com.ra.base_spring_boot.model.enums.CancellationPolicyStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CancellationPolicyRepo extends JpaRepository<CancellationPolicy,Integer> {
    boolean existsByName(String name);

    Page<CancellationPolicy> findByStatus(CancellationPolicyStatus status, Pageable pageable);

    @Query("""
    SELECT p FROM CancellationPolicy p
    WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :kw, '%'))
       OR p.descriptions LIKE CONCAT('%', :kw, '%')
""")
    Page<CancellationPolicy> searchByKeyword(@Param("kw") String keyword, Pageable pageable);

    @Query("""
    SELECT p FROM CancellationPolicy p
    WHERE (LOWER(p.name) LIKE LOWER(CONCAT('%', :kw, '%'))
       OR p.descriptions LIKE CONCAT('%', :kw, '%'))
      AND p.status = :status
""")
    Page<CancellationPolicy> searchByKeywordAndStatus(@Param("kw") String keyword,
                                                      @Param("status") CancellationPolicyStatus status,
                                                      Pageable pageable);


}
