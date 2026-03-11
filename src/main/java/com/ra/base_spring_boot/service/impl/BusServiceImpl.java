package com.ra.base_spring_boot.service.impl;

import com.ra.base_spring_boot.dto.req.BusCreateRequest;
import com.ra.base_spring_boot.dto.req.BusUpdateRequest;
import com.ra.base_spring_boot.dto.resp.BusDTO;
import com.ra.base_spring_boot.dto.resp.page.PaginationResponse;
import com.ra.base_spring_boot.dto.resp.page.PaginationDTO;
import com.ra.base_spring_boot.model.entity.Bus;
import com.ra.base_spring_boot.model.entity.BusCompany;
import com.ra.base_spring_boot.model.enums.BusStatus;
import com.ra.base_spring_boot.repository.BusRepository;
import com.ra.base_spring_boot.repository.BusCompanyRepository;
import com.ra.base_spring_boot.service.BusService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BusServiceImpl implements BusService {
    private final BusRepository busRepository;
    private final BusCompanyRepository busCompanyRepository;

    @Override
    public PaginationResponse<BusDTO> getAll(String search, int page, int size, String[] sort) {
        Sort.Direction direction = sort.length > 1 && sort[1].equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sort[0]));
        Specification<Bus> spec = (root, query, cb) -> {
            if (org.springframework.util.StringUtils.hasText(search)) {
                return cb.or(
                    cb.like(cb.lower(root.get("name")), "%" + search.toLowerCase() + "%"),
                    cb.like(cb.lower(root.get("licensePlate")), "%" + search.toLowerCase() + "%")
                );
            }
            return cb.conjunction();
        };
        Page<Bus> pageResult = busRepository.findAll(spec, pageable);
        List<BusDTO> items = pageResult.getContent().stream().map(this::toResponse).collect(Collectors.toList());
        PaginationResponse<BusDTO> resp = new PaginationResponse<>();
        resp.setItems(items);
        resp.setPagination(
            PaginationDTO.builder()
                .currentPage(page + 1)
                .pageSize(size)
                .totalPages(pageResult.getTotalPages())
                .totalItems(pageResult.getTotalElements())
                .build()
        );
        return resp;
    }

    @Override
    public BusDTO create(BusCreateRequest request) {
        BusCompany company = busCompanyRepository.findById(request.getCompanyId())
                .orElseThrow(() -> new EntityNotFoundException("Company not found"));
        Bus bus = new Bus();
        bus.setName(request.getName());
        bus.setDescriptions(request.getDescriptions());
        bus.setLicensePlate(request.getLicensePlate());
        bus.setCapacity(request.getCapacity());
        bus.setCompany(company);
        bus.setStatus(BusStatus.ENABLED);
        bus = busRepository.save(bus);
        return toResponse(bus);
    }

    @Override
    public BusDTO update(Integer id, BusUpdateRequest request) {
        Bus bus = busRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Bus not found"));
        BusCompany company = busCompanyRepository.findById(request.getCompanyId())
                .orElseThrow(() -> new EntityNotFoundException("Company not found"));
        bus.setName(request.getName());
        bus.setDescriptions(request.getDescriptions());
        bus.setLicensePlate(request.getLicensePlate());
        bus.setCapacity(request.getCapacity());
        bus.setCompany(company);
        bus = busRepository.save(bus);
        return toResponse(bus);
    }

    @Override
    public void softDelete(Integer id) {
        Bus bus = busRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Bus not found"));
        bus.setStatus(BusStatus.DISABLED);
        busRepository.save(bus);
    }

    @Override
    public BusDTO getById(Integer id) {
        Bus bus = busRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Bus not found"));
        return toResponse(bus);
    }

    private BusDTO toResponse(Bus bus) {
        BusDTO resp = new BusDTO();
        resp.setId(bus.getId());
        resp.setName(bus.getName());
        resp.setDescriptions(bus.getDescriptions());
        resp.setLicensePlate(bus.getLicensePlate());
        resp.setCapacity(bus.getCapacity());
        resp.setCompanyId(bus.getCompany().getId());
        resp.setStatus(bus.getStatus() != null ? bus.getStatus().name() : null);
        return resp;
    }
}
