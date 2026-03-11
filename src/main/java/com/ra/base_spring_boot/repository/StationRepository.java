package com.ra.base_spring_boot.repository;

import com.ra.base_spring_boot.dto.req.StationDto;
import com.ra.base_spring_boot.dto.resp.PopularStationDTO;
import com.ra.base_spring_boot.dto.resp.StationLocationDTO;
import com.ra.base_spring_boot.model.entity.Station;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StationRepository extends JpaRepository<Station, Integer> {
    boolean existsByName(String name);

    Page<Station> getStationsByNameContainingIgnoreCase(String name, Pageable pageable);

    @Query("SELECT new com.ra.base_spring_boot.dto.resp.PopularStationDTO(st.id, st.name, st.location, COUNT(t.id)) " +
            "FROM Ticket t " +
            "JOIN t.schedule sch " +
            "JOIN sch.bus b " +
            "JOIN b.busStations bs " +
            "JOIN bs.station st " +
            "GROUP BY st.id, st.name, st.location " +
            "ORDER BY COUNT(t.id) DESC")
    List<PopularStationDTO> findPopularStations();

    @Query("SELECT DISTINCT new com.ra.base_spring_boot.dto.resp.StationLocationDTO(s.location) FROM Station s WHERE s.location IS NOT NULL")
    List<StationLocationDTO> findDistinctLocations();
}
