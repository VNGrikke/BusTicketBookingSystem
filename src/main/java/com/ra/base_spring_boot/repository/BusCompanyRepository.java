package com.ra.base_spring_boot.repository;

import com.ra.base_spring_boot.dto.resp.PopularBusCompanyDTO;
import com.ra.base_spring_boot.model.entity.BusCompany;
import com.ra.base_spring_boot.model.enums.BusCompanyStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BusCompanyRepository extends JpaRepository<BusCompany, Integer> {
    Page<BusCompany> findByStatusAndCompanyNameContainingIgnoreCase(BusCompanyStatus status, String name, Pageable pageable);
    Page<BusCompany> findByStatus(BusCompanyStatus status, Pageable pageable);

    @Query("SELECT new com.ra.base_spring_boot.dto.resp.PopularBusCompanyDTO(bc.id, bc.companyName, bc.image, COUNT(t.id)) " +
            "FROM Ticket t " +
            "JOIN t.seat s " +
            "JOIN s.bus b " +
            "JOIN b.company bc " +
            "GROUP BY bc.id, bc.companyName, bc.image " +
            "ORDER BY COUNT(t.id) DESC")
    List<PopularBusCompanyDTO> findPopularBusCompanies();
}
