package com.ra.base_spring_boot.repository.ticket;


import com.ra.base_spring_boot.dto.response.ticketSnapshot.PopularStationDTO;
import com.ra.base_spring_boot.model.entity.TicketSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;


public interface TicketSnapshotRepo extends JpaRepository<TicketSnapshot, Integer> {

        @Query(value = """
        SELECT 
            ts.route_id_snapshot,
            ds.name AS departure_station_name,
            asn.name AS arrival_station_name,
            COUNT(ts.id) AS total_tickets
        FROM ticket_snapshot ts
        JOIN station ds ON ts.departure_station_id_snapshot = ds.id
        JOIN station asn ON ts.arrival_station_id_snapshot = asn.id
        GROUP BY ts.route_id_snapshot, ds.name, asn.name
        ORDER BY total_tickets DESC, ts.route_id_snapshot ASC
        LIMIT 5
        """, nativeQuery = true)
        List<Object[]> findTop5PopularRoutesRaw();

        // 5 bến xe xuất phát có nhiều vé nhất
        @Query(value = "SELECT ds.name AS stationName, COUNT(ts.id) AS ticketCount " +
                "FROM ticket_snapshot ts " +
                "JOIN station ds ON ts.departure_station_id_snapshot = ds.id " +
                "GROUP BY ds.name " +
                "ORDER BY ticketCount DESC " +
                "LIMIT 5",
                nativeQuery = true)
        List<Object[]> findTop5DepartureStationsRaw();



        // 5 nhà xe phổ biến nhất
        @Query(value = """
        SELECT 
            ts.company_id_snapshot,
            c.company_name AS company_name,
            COUNT(ts.id) AS total_tickets
        FROM ticket_snapshot ts
        JOIN bus_company c ON ts.company_id_snapshot = c.id
        GROUP BY ts.company_id_snapshot, c.company_name
        ORDER BY total_tickets DESC, ts.company_id_snapshot ASC
        LIMIT 5
        """, nativeQuery = true)
        List<Object[]> findTop5CompaniesRaw();

}



