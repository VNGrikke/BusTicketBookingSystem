package com.ra.base_spring_boot.service.impl;

import com.ra.base_spring_boot.dto.req.BusCompanyRequest;
import com.ra.base_spring_boot.dto.resp.BusCompanyResponse;
import com.ra.base_spring_boot.dto.resp.page.PaginationResponse;
import com.ra.base_spring_boot.dto.resp.page.PaginationDTO;
import com.ra.base_spring_boot.model.entity.BusCompany;
import com.ra.base_spring_boot.model.enums.BusCompanyStatus;
import com.ra.base_spring_boot.repository.BusCompanyRepository;
import com.ra.base_spring_boot.service.BusCompanyService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BusCompanyServiceImpl implements BusCompanyService {

    private final BusCompanyRepository repository;

    private BusCompanyResponse mapToResp(BusCompany entity) {
        return BusCompanyResponse.builder()
                .id(entity.getId())
                .companyName(entity.getCompanyName())
                .image(entity.getImage())
                .descriptions(entity.getDescriptions())
                .status(entity.getStatus())
                .build();
    }



    @Override
    public PaginationResponse<BusCompanyResponse> getAll(String search, int page, int size, String[] sort) {
        Sort.Direction direction = sort.length > 1 && sort[1].equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(direction, sort[0]));
        Page<BusCompanyResponse> pageResult;
        if (search != null && !search.trim().isEmpty()) {
            pageResult = repository.findByStatusAndCompanyNameContainingIgnoreCase(
                    BusCompanyStatus.ENABLED, search, pageRequest
            ).map(this::mapToResp);
        } else {
            pageResult = repository.findByStatus(BusCompanyStatus.ENABLED, pageRequest)
                    .map(this::mapToResp);
        }
        PaginationResponse<BusCompanyResponse> response = new PaginationResponse<>();
        response.setItems(pageResult.getContent());
        response.setPagination(PaginationDTO.builder()
                .currentPage(page + 1)
                .pageSize(size)
                .totalPages(pageResult.getTotalPages())
                .totalItems(pageResult.getTotalElements())
                .build());
        return response;
    }

    @Override
    public Optional<BusCompanyResponse> getById(Integer id) {
        return repository.findById(id).map(this::mapToResp);
    }

    @Override
    public BusCompanyResponse create(BusCompanyRequest req) {
        BusCompany busCompany = BusCompany.builder()
                .companyName(req.getCompanyName())
                .image(req.getImage())
                .descriptions(req.getDescriptions())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .status(BusCompanyStatus.ENABLED)
                .build();
        return mapToResp(repository.save(busCompany));
    }

    @Override
    public Optional<BusCompanyResponse> update(Integer id, BusCompanyRequest req) {
        return repository.findById(id).map(existing -> {
            existing.setCompanyName(req.getCompanyName());
            existing.setImage(req.getImage());
            existing.setDescriptions(req.getDescriptions());
            existing.setUpdatedAt(LocalDateTime.now());
            return mapToResp(repository.save(existing));
        });
    }

    @Override
    public boolean delete(Integer id) {
        return repository.findById(id).map(busCompany -> {
            busCompany.setStatus(BusCompanyStatus.DISABLED);
            repository.save(busCompany);
            return true;
        }).orElse(false);
    }
}
