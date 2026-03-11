package com.ra.base_spring_boot.repository.bus;

import com.ra.base_spring_boot.model.entity.BusCompany;
import com.ra.base_spring_boot.model.enums.BusCompanyStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BusCompanyRepo extends JpaRepository<BusCompany,Integer> {
    boolean existsByCompanyName(String companyName);

    boolean existsByCompanyNameAndIdNot(String newName, Integer id);

    Page<BusCompany> findByStatus(BusCompanyStatus status, Pageable pageable);

    Page<BusCompany> findByCompanyNameContainingIgnoreCase(String keyword, Pageable pageable);

    Page<BusCompany> findByCompanyNameContainingIgnoreCaseAndStatus(String keyword, BusCompanyStatus status, Pageable pageable);

    @Query("""
      select distinct c from BusCompany c
      join CompanyStation cs on cs.company = c
      where cs.station.id = :stationId
        and (:status is null or c.status = :status)
        and (:kw is null or lower(c.companyName) like lower(concat('%', :kw, '%')))
    """)
    Page<BusCompany> searchByStation(
            @Param("stationId") Integer stationId,
            @Param("kw") String keyword,
            @Param("status") BusCompanyStatus status,
            Pageable pageable
    );

}
