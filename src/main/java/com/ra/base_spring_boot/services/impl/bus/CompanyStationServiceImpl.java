package com.ra.base_spring_boot.services.impl.bus;

import com.ra.base_spring_boot.dto.request.company.SyncCompanyStationsRequest;
import com.ra.base_spring_boot.dto.request.company.UnregisterCompanyStationRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.company_station.CompanyStationItemDTO;
import com.ra.base_spring_boot.dto.response.company_station.CompanyStationMutationDTO;
import com.ra.base_spring_boot.dto.request.company.RegisterCompanyStationRequest;
import com.ra.base_spring_boot.dto.response.page.PaginationDTO;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.model.entity.BusCompany;
import com.ra.base_spring_boot.model.entity.Station;
import com.ra.base_spring_boot.model.entity.ids.CompanyStationId;
import com.ra.base_spring_boot.model.entity.weeks.CompanyStation;
import com.ra.base_spring_boot.model.enums.BusCompanyStatus;
import com.ra.base_spring_boot.model.enums.ScheduleStatus;
import com.ra.base_spring_boot.model.enums.StationStatus;
import com.ra.base_spring_boot.repository.bus.BusCompanyRepo;
import com.ra.base_spring_boot.repository.bus.BusCompanyStationRepo;
import com.ra.base_spring_boot.repository.station.StationRepo;
import com.ra.base_spring_boot.services.CompanyStationService;
import com.ra.base_spring_boot.validate.ValidDisplayList;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CompanyStationServiceImpl implements CompanyStationService {

    private final BusCompanyRepo busCompanyRepo;
    private final StationRepo stationRepo;
    private final ValidDisplayList validDisplayList;
    private final BusCompanyStationRepo companyStationRepo;

    @Override
    @Transactional
    public ApiResponse<PaginationResponse<CompanyStationItemDTO>> listCompaniesByStation(
            Integer stationId,
            int page, int size, String sort,
            String keyword, BusCompanyStatus status
    ) {
        Station st = stationRepo.findById(stationId)
                .orElseThrow(() -> new NoSuchElementException("Station not found"));

        if (page < 0 || size <= 0) throw new HttpBadRequest("Invalid page/size");

        String sortDir = (sort == null || sort.isBlank()) ? "asc" : sort.trim().toLowerCase();
        if (!sortDir.equals("asc") && !sortDir.equals("desc")) {
            throw new HttpBadRequest("Invalid sort direction (asc|desc)");
        }
        Sort sortSpec = sortDir.equals("desc")
                ? Sort.by("createdAt").descending()
                : Sort.by("createdAt").ascending();

        Pageable pageable = PageRequest.of(page, size, sortSpec);


        if (!isAdmin()) {
            status = BusCompanyStatus.ENABLED;
        }

        String kw = (keyword == null || keyword.isBlank()) ? null : keyword.trim();

        Page<BusCompany> companyPage = busCompanyRepo.searchByStation(stationId, kw, status, pageable);

        List<CompanyStationItemDTO> items = companyPage.getContent().stream().map(c ->
                CompanyStationItemDTO.builder()
                        .companyId(c.getId())
                        .companyName(c.getCompanyName())
                        .image(c.getImage())
                        .descriptions(c.getDescriptions())
                        .status(c.getStatus())
                        .companyCreatedAt(c.getCreatedAt())
                        .stationId(st.getId())
                        .stationName(st.getName())
                        .build()
        ).toList();

        PaginationDTO pagination = PaginationDTO.builder()
                .currentPage(page)
                .pageSize(size)
                .totalPages(companyPage.getTotalPages() == 0 ? 1 : companyPage.getTotalPages())
                .totalItems(companyPage.getTotalElements())
                .build();

        PaginationResponse<CompanyStationItemDTO> result =
                PaginationResponse.<CompanyStationItemDTO>builder()
                        .items(items)
                        .pagination(pagination)
                        .build();

        return ApiResponse.success(result, "Company list by station");
    }

    @Override
    @Transactional
    public ApiResponse<CompanyStationMutationDTO> register(RegisterCompanyStationRequest req) {
        BusCompany company = busCompanyRepo.findById(req.getCompanyId())
                .orElseThrow(() -> new HttpBadRequest("Bus company not found"));
        Station station = stationRepo.findById(req.getStationId())
                .orElseThrow(() -> new HttpBadRequest("Station not found"));

        if (company.getStatus() != BusCompanyStatus.ENABLED) {
            throw new HttpBadRequest("Company is not active");
        }
        if (station.getStatus() != StationStatus.ENABLED) {
            throw new HttpBadRequest("Station is not active");
        }

        if (companyStationRepo.existsByCompany_IdAndStation_Id(company.getId(), station.getId())) {
            throw new HttpBadRequest("Company already registered in this station");
        }

        CompanyStation cs = new CompanyStation();
        cs.setId(new CompanyStationId(company.getId(), station.getId()));
        cs.setCompany(company);
        cs.setStation(station);
        companyStationRepo.save(cs);

        CompanyStationMutationDTO dto = CompanyStationMutationDTO.builder()
                .companyId(company.getId())
                .companyName(company.getCompanyName())
                .stationId(station.getId())
                .stationName(station.getName())
                .action("ATTACH")
                .timestamp(LocalDateTime.now())
                .build();

        return ApiResponse.success(dto, "Registered company in station successfully");
    }


    @Override
    @Transactional
    public ApiResponse<CompanyStationMutationDTO> unregister(UnregisterCompanyStationRequest req) {
        BusCompany company = busCompanyRepo.findById(req.getCompanyId())
                .orElseThrow(() -> new HttpBadRequest("Bus company not found"));
        Station station = stationRepo.findById(req.getStationId())
                .orElseThrow(() -> new HttpBadRequest("Station not found"));

        CompanyStationId id = new CompanyStationId(company.getId(), station.getId());
        if (!companyStationRepo.existsById(id)) {
            throw new HttpBadRequest("Company is not registered in this station");
        }

        // nếu có lịch trình đang chạy thì không cho gỡ
        if (companyStationRepo.companyHasActiveSchedulesAtStation(req.getCompanyId(), req.getStationId(),
                List.of(ScheduleStatus.OPEN))) {
            throw new HttpBadRequest("Cannot detach: company has active schedules at this station");
        }


        companyStationRepo.deleteById(id);

        return ApiResponse.success(
                CompanyStationMutationDTO.builder()
                        .companyId(company.getId())
                        .companyName(company.getCompanyName())
                        .stationId(station.getId())
                        .stationName(station.getName())
                        .action("DETACH")
                        .timestamp(LocalDateTime.now())
                        .build(),
                "Unregistered company from station successfully"
        );
    }

    @Override
    @Transactional
    public ApiResponse<CompanyStationMutationDTO> sync(SyncCompanyStationsRequest req) {
        BusCompany company = busCompanyRepo.findById(req.getCompanyId())
                .orElseThrow(() -> new HttpBadRequest("Bus company not found"));
        if (company.getStatus() != BusCompanyStatus.ENABLED) {
            throw new HttpBadRequest("Company is not active");
        }

        // validate target
        Set<Integer> target = new HashSet<>(req.getStationIds());
        Map<Integer, Station> stationMap = stationRepo.findAllById(target).stream()
                .collect(Collectors.toMap(Station::getId, s -> s));
        for (Integer stId : target) {
            Station st = stationMap.get(stId);
            if (st == null) throw new HttpBadRequest("Station not found: " + stId);
            if (st.getStatus() != StationStatus.ENABLED) {
                throw new HttpBadRequest("Station is not active: " + st.getName());
            }
        }

        // current set
        Set<Integer> cur = new HashSet<>(companyStationRepo.findStationIdsByCompanyId(company.getId()));

        Set<Integer> toAdd = new HashSet<>(target);   toAdd.removeAll(cur);
        Set<Integer> toRemove = new HashSet<>(cur);   toRemove.removeAll(target);

        //Chặn remove nếu có schedule active tại bất kỳ station nào trong toRemove
        for (Integer stId : toRemove) {
            boolean busy = companyStationRepo.companyHasActiveSchedulesAtStation(
                    company.getId(), stId, List.of(ScheduleStatus.OPEN)
            );
            if (busy) {
                throw new HttpBadRequest("Cannot detach station " + stId + ": active schedules exist");
            }
        }

        // add
        for (Integer stId : toAdd) {
            CompanyStation cs = new CompanyStation();
            cs.setId(new CompanyStationId(company.getId(), stId));
            cs.setCompany(company);
            cs.setStation(stationMap.get(stId));
            companyStationRepo.save(cs);
        }
        // remove
        for (Integer stId : toRemove) {
            companyStationRepo.deleteById(new CompanyStationId(company.getId(), stId));
        }

        return ApiResponse.success(
                CompanyStationMutationDTO.builder()
                        .companyId(company.getId())
                        .companyName(company.getCompanyName())
                        .stationId(null)
                        .stationName(null)
                        .action("SYNC")
                        .timestamp(LocalDateTime.now())
                        .build(),
                String.format("Synced stations. Added: %d, Removed: %d", toAdd.size(), toRemove.size())
        );
    }

    //helper -------------------------------------------------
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
