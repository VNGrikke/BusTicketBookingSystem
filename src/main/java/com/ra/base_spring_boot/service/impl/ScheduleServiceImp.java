package com.ra.base_spring_boot.service.impl;

import com.ra.base_spring_boot.dto.req.ScheduleRequestDTO;
import com.ra.base_spring_boot.dto.resp.page.PaginationResponse;
import com.ra.base_spring_boot.dto.resp.ScheduleResponseDTO;
import com.ra.base_spring_boot.dto.resp.page.PaginationDTO;
import com.ra.base_spring_boot.model.entity.Bus;
import com.ra.base_spring_boot.model.entity.Route;
import com.ra.base_spring_boot.model.entity.Schedule;
import com.ra.base_spring_boot.model.enums.ScheduleStatus;
import com.ra.base_spring_boot.repository.BusRepository;
import com.ra.base_spring_boot.repository.RouteRepository;
import com.ra.base_spring_boot.repository.ScheduleRepository;
import com.ra.base_spring_boot.service.ScheduleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ScheduleServiceImp implements ScheduleService {

    private final ScheduleRepository scheduleRepository;
    private final RouteRepository routeRepository;
    private final BusRepository busRepository;

    @Override
    public PaginationResponse<ScheduleResponseDTO> getAllSchedules(String search, int page, int size, String[] sort) {
        Sort.Direction direction = sort.length > 1 && sort[1].equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(direction, sort[0]));
        Page<Schedule> schedulePage;
        if (search != null && !search.trim().isEmpty()) {
            schedulePage = scheduleRepository.findByBus_NameContainingIgnoreCase(search, pageRequest);
        } else {
            schedulePage = scheduleRepository.findAll(pageRequest);
        }
        return convertToPaginationResponse(schedulePage);
    }

    @Override
    @Transactional
    public ScheduleResponseDTO createSchedule(ScheduleRequestDTO dto) {
        if (!dto.getDepartureTime().isBefore(dto.getArrivalTime())) {
            throw new RuntimeException("Thời gian khởi hành phải trước thời gian đến");
        }

        if (dto.getAvailableSeat() > dto.getTotalSeats()) {
            throw new RuntimeException("Số ghế trống không được vượt quá tổng số ghế");
        }

        Schedule schedule = new Schedule();
        schedule.setDepartureTime(dto.getDepartureTime());
        schedule.setArrivalTime(dto.getArrivalTime());
        schedule.setAvailableSeat(dto.getAvailableSeat());
        schedule.setTotalSeats(dto.getTotalSeats());
        schedule.setStatus(ScheduleStatus.valueOf(dto.getStatus()));

        // Set Bus entity
        Bus bus = busRepository.findById(dto.getBusId())
                .orElseThrow(() -> new RuntimeException("Bus not found"));
        schedule.setBus(bus);
        // Set Route entity
        Route route = routeRepository.findById(dto.getRouteId())
                .orElseThrow(() -> new RuntimeException("Route not found"));
        schedule.setRoute(route);

        Schedule savedSchedule = scheduleRepository.save(schedule);
        return convertToResponseDTO(savedSchedule);
    }

    @Override
    @Transactional
    public ScheduleResponseDTO updateSchedule(Integer id, ScheduleRequestDTO dto) {
        Schedule existingSchedule = scheduleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lịch trình với id: " + id));

        // Validate departure time is before arrival time
        if (!dto.getDepartureTime().isBefore(dto.getArrivalTime())) {
            throw new RuntimeException("Thời gian khởi hành phải trước thời gian đến");
        }

        // Validate available seats <= total seats
        if (dto.getAvailableSeat() > dto.getTotalSeats()) {
            throw new RuntimeException("Số ghế trống không được vượt quá tổng số ghế");
        }

        existingSchedule.setDepartureTime(dto.getDepartureTime());
        existingSchedule.setArrivalTime(dto.getArrivalTime());
        existingSchedule.setAvailableSeat(dto.getAvailableSeat());
        existingSchedule.setTotalSeats(dto.getTotalSeats());
        existingSchedule.setStatus(ScheduleStatus.valueOf(dto.getStatus()));

        Schedule updatedSchedule = scheduleRepository.save(existingSchedule);
        return convertToResponseDTO(updatedSchedule);
    }

    @Override
    public ScheduleResponseDTO getScheduleById(Integer id) {
        Schedule schedule = scheduleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lịch trình với id: " + id));
        return convertToResponseDTO(schedule);
    }

    @Override
    @Transactional
    public void deleteSchedule(Integer id) {
        Schedule existingSchedule = scheduleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lịch trình với id: " + id));
        scheduleRepository.delete(existingSchedule);
    }

    private ScheduleResponseDTO convertToResponseDTO(Schedule schedule) {
        ScheduleResponseDTO dto = new ScheduleResponseDTO();
        dto.setId(schedule.getId());

        // Safely get bus name
        if (schedule.getBus() != null) {
            dto.setBusName(schedule.getBus().getName());
        } else {
            dto.setBusName("N/A");
        }

        // Safely get route station names
        if (schedule.getRoute() != null) {
            if (schedule.getRoute().getDepartureStation() != null) {
                dto.setDepartureStationName(schedule.getRoute().getDepartureStation().getName());
            } else {
                dto.setDepartureStationName("N/A");
            }

            if (schedule.getRoute().getArrivalStation() != null) {
                dto.setArrivalStationName(schedule.getRoute().getArrivalStation().getName());
            } else {
                dto.setArrivalStationName("N/A");
            }
        } else {
            dto.setDepartureStationName("N/A");
            dto.setArrivalStationName("N/A");
        }

        dto.setDepartureTime(schedule.getDepartureTime());
        dto.setArrivalTime(schedule.getArrivalTime());
        dto.setAvailableSeat(schedule.getAvailableSeat());
        dto.setTotalSeats(schedule.getTotalSeats());
        dto.setStatus(schedule.getStatus().name());
        log.debug("Converting schedule ID {}: availableSeat={}, totalSeats={}",
                schedule.getId(),
                schedule.getAvailableSeat(),
                schedule.getTotalSeats());
        return dto;
    }

    private PaginationResponse<ScheduleResponseDTO> convertToPaginationResponse(Page<Schedule> schedulePage) {
        try {
            PaginationResponse<ScheduleResponseDTO> response = new PaginationResponse<>();

            // Convert content
            List<ScheduleResponseDTO> items = schedulePage.getContent()
                    .stream()
                    .map(this::convertToResponseDTO)
                    .collect(Collectors.toList());
            response.setItems(items);

            // Create pagination info - Đảm bảo pagination không null
            PaginationDTO pagination = new PaginationDTO();
            pagination.setCurrentPage(schedulePage.getNumber());
            pagination.setPageSize(schedulePage.getSize());
            pagination.setTotalPages(schedulePage.getTotalPages());
            pagination.setTotalItems(schedulePage.getTotalElements());
            response.setPagination(pagination);

            log.info("Created pagination response with {} items, page {}/{}, total items: {}",
                    items.size(),
                    pagination.getCurrentPage(),
                    pagination.getTotalPages(),
                    pagination.getTotalItems());

            return response;
        } catch (Exception e) {
            log.error("Error in convertToPaginationResponse: ", e);
            throw new RuntimeException("Lỗi khi tạo response pagination", e);
        }
    }
}