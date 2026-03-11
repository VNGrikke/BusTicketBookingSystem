package com.ra.base_spring_boot.service;

import com.ra.base_spring_boot.dto.resp.BannerResponseDTO;
import com.ra.base_spring_boot.dto.resp.PopularRouteResponseDTO;
import com.ra.base_spring_boot.dto.resp.PopularBusCompanyDTO;
import com.ra.base_spring_boot.dto.resp.PopularStationDTO;
import com.ra.base_spring_boot.dto.resp.StationLocationDTO;
import java.util.List;

public interface HomeService {
    List<BannerResponseDTO> getActiveBanners();
    List<PopularRouteResponseDTO> getPopularRoutes();
    List<PopularBusCompanyDTO> getPopularBusCompanies();
    List<PopularStationDTO> getPopularStations();
    List<StationLocationDTO> getStationLocations();
}
