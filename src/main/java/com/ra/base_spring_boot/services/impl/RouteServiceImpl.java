package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.dto.request.route.CreateRouteRequest;
import com.ra.base_spring_boot.dto.request.route.UpdateRouteRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.page.PaginationDTO;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.dto.response.route.RouteResponseDTO;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.model.entity.Route;
import com.ra.base_spring_boot.model.entity.Station;
import com.ra.base_spring_boot.model.enums.RouteStatus;
import com.ra.base_spring_boot.model.enums.StationStatus;
import com.ra.base_spring_boot.model.enums.TicketStatus;
import com.ra.base_spring_boot.repository.route.RouteRepo;
import com.ra.base_spring_boot.repository.station.StationRepo;
import com.ra.base_spring_boot.repository.ticket.TicketRepo;
import com.ra.base_spring_boot.services.RouteService;
import com.ra.base_spring_boot.validate.ValidDisplayList;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class RouteServiceImpl implements RouteService {

    private final RouteRepo routeRepo;
    private final ValidDisplayList validDisplayList;
    private final StationRepo stationRepo;
    private final TicketRepo ticketRepo;
    private static final Set<TicketStatus> VALID_FOR_CUTOFF = Set.of(TicketStatus.PAID);
    private static final int CUT_OFF_MIN = 30;


    @Override
    public ApiResponse<PaginationResponse<RouteResponseDTO>> listRoutes(
            int page, int size, String sort, String keyword, RouteStatus status
    ) {
        validDisplayList.validPage(page, size, (int) routeRepo.count());
        String sortDir = (sort == null || sort.isBlank()) ? "asc" : sort.trim().toLowerCase();
        validDisplayList.validSort(sortDir);

        Sort sortSpec = sortDir.equals("desc")
                ? Sort.by("createdAt").descending()
                : Sort.by("createdAt").ascending();

        Pageable pageable = PageRequest.of(page, size, sortSpec);

        // non-admin chỉ thấy ENABLED
        if (!isAdmin()) {
            status = RouteStatus.ENABLED;
        }

        Page<Route> routePage;
        boolean hasKeyword = keyword != null && !keyword.isBlank();
        String kw = hasKeyword ? keyword.trim() : null;

        if (hasKeyword && status != null) {
            routePage = routeRepo.searchByStationAndStatus(kw, status, pageable);
        } else if (hasKeyword) {
            routePage = routeRepo.searchByStation(kw, pageable);
        } else if (status != null) {
            routePage = routeRepo.findByStatus(status, pageable);
        } else {
            routePage = routeRepo.findAll(pageable);
        }

        List<RouteResponseDTO> items = routePage.getContent()
                .stream()
                .map(this::mapToResp)
                .toList();

        PaginationDTO pagination = PaginationDTO.builder()
                .currentPage(page)
                .pageSize(size)
                .totalPages(routePage.getTotalPages() == 0 ? 1 : routePage.getTotalPages())
                .totalItems(routePage.getTotalElements())
                .build();

        PaginationResponse<RouteResponseDTO> result = PaginationResponse.<RouteResponseDTO>builder()
                .items(items)
                .pagination(pagination)
                .build();

        return ApiResponse.success(result, "Route list");
    }

    @Override
    public ApiResponse<RouteResponseDTO> getRouteById(Integer id) {
        Route r = routeRepo.findByIdWithStations(id)
                .orElseThrow(() -> new NoSuchElementException("Route not found"));

        if (!isAdmin() && r.getStatus() != RouteStatus.ENABLED) {
            throw new NoSuchElementException("Route not found");
        }

        return ApiResponse.success(mapToResp(r), "Route detail");
    }


    @Transactional
    @Override
    public ApiResponse<RouteResponseDTO> createRoute(CreateRouteRequest req) {

        if (req.getDepartureStationId().equals(req.getArrivalStationId())) {
            throw new HttpBadRequest("Departure and arrival must be different stations");
        }

        Station dep = stationRepo.findById(req.getDepartureStationId())
                .orElseThrow(() -> new NoSuchElementException("Departure station not found"));
        Station arr = stationRepo.findById(req.getArrivalStationId())
                .orElseThrow(() -> new NoSuchElementException("Arrival station not found"));

        if (dep.getStatus() != StationStatus.ENABLED || arr.getStatus() != StationStatus.ENABLED) {
            throw new HttpBadRequest("Both stations must be ENABLED");
        }

        // không trùng tuyến cùng chiều (ngược chiều thì OK)
        if (routeRepo.existsByDepartureStationIdAndArrivalStationId(dep.getId(), arr.getId())) {
            throw new HttpBadRequest("Route already exists for this direction");
        }

        Route route = new Route();
        route.setDepartureStation(dep);
        route.setArrivalStation(arr);
        route.setPrice(req.getPrice());
        route.setDuration(req.getDuration());
        route.setDistance(req.getDistance());
        route.setStatus(RouteStatus.ENABLED);

        try {
            Route saved = routeRepo.save(route);
            return ApiResponse.success(mapToResp(saved), "Route created successfully");
        } catch (DataIntegrityViolationException e) {
            // phòng race: 2 request song song vượt qua check exists
            throw new HttpBadRequest("Route already exists for this direction");
        }
    }

    @Override
    public ApiResponse<Void> deleteRouteById(Integer id) {
        Route r = routeRepo.findByIdWithStations(id)
                .orElseThrow(() -> new NoSuchElementException("Route not found"));
        r.setStatus(RouteStatus.DISABLED);
        routeRepo.save(r);
        return ApiResponse.success(null, "Route deleted successfully");
    }

    @Transactional
    @Override
    public ApiResponse<RouteResponseDTO> updateRoute(Integer id, UpdateRouteRequest req) {
        Route route = routeRepo.findByIdWithStations(id)
                .orElseThrow(() -> new NoSuchElementException("Route not found"));

        Integer newDepId = req.getDepartureStationId() != null ? req.getDepartureStationId() : route.getDepartureStation().getId();
        Integer newArrId = req.getArrivalStationId() != null ? req.getArrivalStationId() : route.getArrivalStation().getId();

        boolean changeDeparture = !newDepId.equals(route.getDepartureStation().getId());
        boolean changeArrival = !newArrId.equals(route.getArrivalStation().getId());
        boolean criticalChange = changeDeparture || changeArrival;

        if (newDepId.equals(newArrId)) throw new HttpBadRequest("Departure and arrival must be different stations");

        Station newDep = route.getDepartureStation();
        Station newArr = route.getArrivalStation();
        if (changeDeparture) {
            newDep = stationRepo.findById(newDepId).orElseThrow(() -> new NoSuchElementException("Departure station not found"));
            if (newDep.getStatus() != StationStatus.ENABLED)
                throw new HttpBadRequest("Departure station must be ENABLED");
        }
        if (changeArrival) {
            newArr = stationRepo.findById(newArrId).orElseThrow(() -> new NoSuchElementException("Arrival station not found"));
            if (newArr.getStatus() != StationStatus.ENABLED)
                throw new HttpBadRequest("Arrival station must be ENABLED");
        }

        if (criticalChange) {
            //  Không cho đổi nếu có vé đang hoạt động trên bất kỳ schedule của route
            LocalDateTime now = LocalDateTime.now();
            boolean hasOngoing = ticketRepo.existsOngoingOnRoute(route.getId(), VALID_FOR_CUTOFF, now);
            if (hasOngoing) {
                throw new HttpBadRequest("Không thể cập nhật điểm đi/đến vì đang có chuyến đang chạy với vé hoạt động.");
            }

            //  Không cho đổi nếu có schedule của route sẽ khởi hành trong ≤30' TỚI và đã có vé hợp lệ
            LocalDateTime edge = now.plusMinutes(CUT_OFF_MIN);
            boolean hasImminentWithTickets = ticketRepo.existsValidTicketsDepartingSoonOnRoute(
                    route.getId(), VALID_FOR_CUTOFF, now, edge);
            if (hasImminentWithTickets) {
                throw new HttpBadRequest("Không thể cập nhật điểm đi/đến khi còn ≤ " + CUT_OFF_MIN +
                        " phút trước giờ khởi hành của một chuyến thuộc tuyến này (đã có vé).");
            }

            // Check trùng cặp station (loại trừ chính nó)
            boolean dup = routeRepo.existsByDepartureStation_IdAndArrivalStation_IdAndIdNot(
                    newDep.getId(), newArr.getId(), route.getId());
            if (dup) throw new HttpBadRequest("Route already exists for this direction");
        }

        // Apply non-null
        if (criticalChange) {
            route.setDepartureStation(newDep);
            route.setArrivalStation(newArr);
        }
        if (req.getPrice() != null) {
            if (req.getPrice() <= 0) throw new HttpBadRequest("Price must be > 0");
            route.setPrice(req.getPrice());
        }
        if (req.getDuration() != null) {
            if (req.getDuration() <= 0) throw new HttpBadRequest("Duration must be > 0");
            route.setDuration(req.getDuration());
        }
        if (req.getDistance() != null) {
            if (req.getDistance() <= 0) throw new HttpBadRequest("Distance must be > 0");
            route.setDistance(req.getDistance());
        }
        if (req.getStatus() != null) {
            route.setStatus(req.getStatus());
        }

        try {
            Route saved = routeRepo.save(route);
            return ApiResponse.success(mapToResp(saved), "Route updated successfully");
        } catch (DataIntegrityViolationException e) {
            throw new HttpBadRequest("Route already exists for this direction");
        }
    }
    //helper-----------------------------------------

    private RouteResponseDTO mapToResp(Route r) {
        return RouteResponseDTO.builder()
                .id(r.getId())
                .departureStationName(r.getDepartureStation().getName())
                .arrivalStationName(r.getArrivalStation().getName())
                .price(r.getPrice())
                .duration(r.getDuration())
                .distance(r.getDistance())
                .status(r.getStatus())
                .createdAt(r.getCreatedAt())
                .updatedAt(r.getUpdatedAt())
                .build();
    }

    private boolean isAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return false;
        for (GrantedAuthority a : auth.getAuthorities()) {
            String r = a.getAuthority();
            if ("ROLE_ADMIN".equals(r) || "ADMIN".equals(r)) return true;
        }
        return false;
    }
}
