package com.ra.base_spring_boot.repository.bus;

import com.ra.base_spring_boot.model.entity.ids.CompanyStationId;
import com.ra.base_spring_boot.model.entity.weeks.CompanyStation;
import com.ra.base_spring_boot.model.enums.ScheduleStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;

public interface BusCompanyStationRepo extends JpaRepository<CompanyStation, CompanyStationId> {
    boolean existsByCompany_IdAndStation_Id(Integer id, Integer id1);

    List<Integer> findStationIdsByCompanyId(Integer id);

    @Query("""
            select (count(s) > 0) from Schedule s
            where s.status in (:activeStatuses)
              and s.bus.company.id = :companyId
              and (s.route.departureStation.id = :stationId
                   or s.route.arrivalStation.id = :stationId)
            """)
    boolean companyHasActiveSchedulesAtStation(Integer companyId, Integer stationId,
                                               Collection<ScheduleStatus> activeStatuses);
}
