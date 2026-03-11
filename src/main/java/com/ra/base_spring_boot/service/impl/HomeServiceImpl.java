package com.ra.base_spring_boot.service.impl;

import com.ra.base_spring_boot.dto.resp.BannerResponseDTO;
import com.ra.base_spring_boot.dto.resp.PopularBusCompanyDTO;
import com.ra.base_spring_boot.dto.resp.PopularRouteResponseDTO;
import com.ra.base_spring_boot.dto.resp.PopularStationDTO;
import com.ra.base_spring_boot.dto.resp.StationLocationDTO;
import com.ra.base_spring_boot.model.entity.Banner;
import com.ra.base_spring_boot.repository.BannerRepository;
import com.ra.base_spring_boot.repository.BusCompanyRepository;
import com.ra.base_spring_boot.repository.StationRepository;
import com.ra.base_spring_boot.repository.TicketRepository;
import com.ra.base_spring_boot.service.HomeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HomeServiceImpl implements HomeService {
    private final BannerRepository bannerRepository;
    private final TicketRepository ticketRepository;
    private final BusCompanyRepository busCompanyRepository;
    private final StationRepository stationRepository;

    @Override
    public List<BannerResponseDTO> getActiveBanners() {
        List<Banner> banners = bannerRepository.findByStatusTrue();
        return banners.stream().map(this::toDTO).collect(Collectors.toList());
    }

    private BannerResponseDTO toDTO(Banner banner) {
        BannerResponseDTO dto = new BannerResponseDTO();
        dto.setId(banner.getId());
        dto.setBannerUrl(banner.getBannerUrl());
        dto.setPosition(banner.getPosition());
        return dto;
    }

    @Override
    public List<PopularRouteResponseDTO> getPopularRoutes() {
        return ticketRepository.findPopularRoutes();
    }

    @Override
    public List<PopularBusCompanyDTO> getPopularBusCompanies() {
        return busCompanyRepository.findPopularBusCompanies();
    }

    @Override
    public List<PopularStationDTO> getPopularStations() {
        return stationRepository.findPopularStations();
    }

    @Override
    public List<StationLocationDTO> getStationLocations() {
        return stationRepository.findDistinctLocations();
    }
}
