package com.ra.base_spring_boot.service.impl;


import com.ra.base_spring_boot.dto.req.StationDto;
import com.ra.base_spring_boot.dto.resp.page.PaginationResponse;
import com.ra.base_spring_boot.dto.resp.page.PaginationDTO;
import com.ra.base_spring_boot.model.entity.Station;
import com.ra.base_spring_boot.repository.StationRepository;
import com.ra.base_spring_boot.security.exception.ExistDataException;
import com.ra.base_spring_boot.service.StationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StationServiceImpl implements StationService {

    @Autowired
    private StationRepository stationRepository;

    @Override
    public Station findById(Integer id) {
        return stationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bến xe với ID " + id));
    }

    @Override
    public Station save(StationDto stationDto) {
        Map<String, String> errors = new HashMap<>();

        if (stationRepository.existsByName(stationDto.getName())){
            errors.put("name", "Ten ben xe da ton tai!");
        }

        if (!errors.isEmpty()){
            throw new ExistDataException(errors);
        }

        Station station = Station.builder()
                .name(stationDto.getName())
                .image(stationDto.getImage())
                .wallpaper(stationDto.getWallpaper())
                .descriptions(stationDto.getDescriptions())
                .location(stationDto.getLocation())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        return stationRepository.save(station);
    }

    @Override
    public Station update(Integer id, StationDto stationDto) {
        Station existing = findById(id);
        existing.setName(stationDto.getName());
        existing.setImage(stationDto.getImage());
        existing.setWallpaper(stationDto.getWallpaper());
        existing.setDescriptions(stationDto.getDescriptions());
        existing.setLocation(stationDto.getLocation());
        return stationRepository.save(existing);
    }

    @Override
    public void delete(Integer id) {
        Station existing = findById(id);
        stationRepository.delete(existing);
    }

    @Override
    public PaginationResponse<StationDto> findAllWithPagination(int page, int size, String name, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("ASC")
                ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Station> stations;
        if (name != null && !name.isEmpty()) {
            stations = stationRepository.getStationsByNameContainingIgnoreCase(name, pageable);
        } else {
            stations = stationRepository.findAll(pageable);
        }
        List<StationDto> items = stations.map(this::mapToDto).getContent();
        PaginationResponse<StationDto> resp = new PaginationResponse<>();
        resp.setItems(items);
        resp.setPagination(PaginationDTO.builder()
                .currentPage(page + 1)
                .pageSize(size)
                .totalPages(stations.getTotalPages())
                .totalItems(stations.getTotalElements())
                .build());
        return resp;
    }

    public StationDto mapToDto(Station station){
        return StationDto.builder()
                        .name(station.getName())
                                .image(station.getImage())
                .wallpaper(station.getWallpaper())
                .descriptions(station.getDescriptions())
                .location(station.getLocation())
                .createdAt(station.getCreatedAt())
                .updatedAt(station.getUpdatedAt())
                .build();
    }
}
