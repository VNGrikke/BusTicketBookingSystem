package com.ra.base_spring_boot.service.impl;

import com.ra.base_spring_boot.dto.req.BulkCreateSeatRequest;
import com.ra.base_spring_boot.dto.req.CreateSeatRequest;
import com.ra.base_spring_boot.dto.resp.SeatResponse;
import com.ra.base_spring_boot.dto.resp.page.PaginationDTO;
import com.ra.base_spring_boot.dto.resp.page.PaginationResponse;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.exception.HttpConflict;
import com.ra.base_spring_boot.exception.HttpNotFound;
import com.ra.base_spring_boot.model.entity.Bus;
import com.ra.base_spring_boot.model.entity.Seat;
import com.ra.base_spring_boot.model.enums.SeatStatus;
import com.ra.base_spring_boot.model.enums.SeatType;
import com.ra.base_spring_boot.repository.BusRepository;
import com.ra.base_spring_boot.repository.SeatRepository;
import com.ra.base_spring_boot.service.SeatService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SeatServiceImpl implements SeatService {

    private final SeatRepository seatRepo;
    private final BusRepository busRepo;

    @Override
    public PaginationResponse<SeatResponse> listByBus(Integer busId, Integer page, Integer size, String status) {
        Bus bus = busRepo.findById(busId)
                .orElseThrow(() -> new HttpNotFound("Không tìm thấy xe"));

        Pageable pageable = PageRequest.of(Math.max(0, page), Math.max(1, size), Sort.by("seatNumberName").ascending());

        Page<Seat> pg = (status == null || status.isBlank())
                ? seatRepo.findByBus_Id(bus.getId(), pageable)
                : seatRepo.findByBus_IdAndStatus(bus.getId(),
                SeatStatus.valueOf(status.trim().toUpperCase()), pageable);

        List<SeatResponse> items = pg.getContent().stream().map(this::toResp).toList();

        PaginationDTO meta = PaginationDTO.builder()
                .currentPage(pg.getNumber())
                .pageSize(pg.getSize())
                .totalPages(pg.getTotalPages())
                .totalItems(pg.getTotalElements())
                .build();

        PaginationResponse<SeatResponse> resp = new PaginationResponse<>();
        resp.setItems(items);
        resp.setPagination(meta);
        return resp;
    }

    @Transactional
    @Override
    public void bulkCreate(Integer busId, BulkCreateSeatRequest req) {
        if (req == null || req.getSeats() == null || req.getSeats().isEmpty())
            throw new HttpBadRequest("Danh sách ghế trống");

        Bus bus = busRepo.findById(busId)
                .orElseThrow(() -> new HttpNotFound("Không tìm thấy xe"));

        // chuẩn hoá & chống trùng trong payload
        List<CreateSeatRequest> input = req.getSeats();
        Set<String> normalized = new LinkedHashSet<>();
        for (CreateSeatRequest s : input) {
            if (s.getSeatNumberName() == null || s.getSeatNumberName().isBlank())
                throw new HttpBadRequest("Thiếu seatNumberName");
            normalized.add(s.getSeatNumberName().trim().toUpperCase());
        }
        if (normalized.size() != input.size())
            throw new HttpBadRequest("Mã ghế bị trùng trong payload");

        // check trùng DB
        List<Seat> existed = seatRepo.findByBus_IdAndSeatNumberNameIn(bus.getId(), normalized);
        if (!existed.isEmpty()) {
            String dup = existed.stream().map(Seat::getSeatNumberName).sorted().collect(Collectors.joining(", "));
            throw new HttpConflict("Các ghế đã tồn tại: " + dup);
        }

        // build và lưu
        List<Seat> toSave = new ArrayList<>();
        for (CreateSeatRequest s : input) {
            Seat seat = new Seat();
            seat.setBus(bus);
            seat.setSeatNumberName(s.getSeatNumberName().trim().toUpperCase());
            seat.setSeatType(s.getSeatType() == null
                    ? SeatType.STANDARD
                    : SeatType.valueOf(s.getSeatType().trim().toUpperCase()));
            seat.setStatus(SeatStatus.AVAILABLE);
            seat.setPriceForSeatType(s.getPriceForSeatType() == null ? 0D : s.getPriceForSeatType());
            toSave.add(seat);
        }
        seatRepo.saveAll(toSave);
    }

    @Transactional
    @Override
    public void delete(Integer busId, Integer seatId) {
        Seat seat = seatRepo.findByIdAndBus_Id(seatId, busId)
                .orElseThrow(() -> new HttpNotFound("Không tìm thấy ghế"));

        if (seat.getStatus() == SeatStatus.BOOKED)
            throw new HttpBadRequest("Không thể xoá ghế đã được đặt");

        if (seat.getTickets() != null && !seat.getTickets().isEmpty())
            throw new HttpBadRequest("Ghế đã có vé, không thể xoá");

        seatRepo.delete(seat);
    }

    private SeatResponse toResp(Seat s) {
        return SeatResponse.builder()
                .id(s.getId())
                .busId(s.getBus().getId())
                .seatNumberName(s.getSeatNumberName())
                .seatType(s.getSeatType().name())
                .status(s.getStatus().name())
                .priceForSeatType(s.getPriceForSeatType())
                .build();
    }
}