package com.ra.base_spring_boot.services.impl.bus;

import com.ra.base_spring_boot.dto.request.bus.CreateBusRequest;
import com.ra.base_spring_boot.dto.request.bus.UpdateBusRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.bus.BusResponseDTO;
import com.ra.base_spring_boot.dto.response.page.PaginationDTO;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.model.entity.Bus;
import com.ra.base_spring_boot.model.entity.BusCompany;
import com.ra.base_spring_boot.model.entity.Seat;
import com.ra.base_spring_boot.model.enums.AutoGenerateSeats;
import com.ra.base_spring_boot.model.enums.BusStatus;
import com.ra.base_spring_boot.model.enums.SeatStatus;
import com.ra.base_spring_boot.model.enums.SeatType;
import com.ra.base_spring_boot.repository.bus.BusCompanyRepo;
import com.ra.base_spring_boot.repository.bus.BusRepo;
import com.ra.base_spring_boot.repository.seat.SeatRepo;
import com.ra.base_spring_boot.services.BusService;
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

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class BusServiceImpl implements BusService {
    private final BusRepo busRepo;
    private final BusCompanyRepo busCompanyRepo;
    private final SeatRepo seatRepo;
    private final ValidDisplayList validDisplayList;

    @Override
    @Transactional
    public ApiResponse<BusResponseDTO> createBus(CreateBusRequest request) {
        String name = request.getName().trim().replaceAll("\\s+", " ");
        String license = request.getLicensePlate().trim().toUpperCase();

        BusCompany company = busCompanyRepo.findById(request.getCompanyId())
                .orElseThrow(() -> new NoSuchElementException("Bus company not found"));

        if (busRepo.existsByLicensePlateIgnoreCase(license)) {
            throw new HttpBadRequest("License plate already exists");
        }

        //  Tên bus unique trong cùng company
        if (busRepo.existsByCompany_IdAndNameIgnoreCase(company.getId(), name)) {
            throw new HttpBadRequest("Bus name already exists in this company");
        }

        Bus bus = new Bus();
        bus.setName(name);
        bus.setCompany(company);
        bus.setDescriptions(
                (request.getDescriptions() == null || request.getDescriptions().isBlank())
                        ? "Chưa có mô tả."
                        : request.getDescriptions().trim()
        );
        bus.setLicensePlate(license);
        bus.setCapacity(request.getCapacity());
        bus.setStatus(BusStatus.ENABLED);

        bus = busRepo.save(bus);

        // Auto-gen ghế
        String autoFlag = request.getAutoGenerateSeats().trim().toUpperCase();
        if (!autoFlag.equals("ON") && !autoFlag.equals("OFF")) {
            throw new HttpBadRequest("autoGenerateSeats must be ON or OFF");
        }

        if (autoFlag.equals("ON")) {
            generateSeatsLinear(bus, request.getCapacity());
        }

        return ApiResponse.success(mapToResponse(bus), "Create bus successfully");
    }

    @Override
    @Transactional
    public ApiResponse<BusResponseDTO> updateBus(Integer id, UpdateBusRequest req) {
        Bus bus = busRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Bus not found"));

        String newName = req.getName() == null ? null
                : req.getName().trim().replaceAll("\\s+", " ");
        String newPlate = req.getLicensePlate() == null ? null
                : req.getLicensePlate().trim().toUpperCase();
        Integer newCompanyId = req.getCompanyId();
        Integer newCap = req.getCapacity();

        AutoGenerateSeats flag = null; // null = giữ nguyên không tự gen
        if (req.getAutoGenerateSeats() != null) {
            try {
                flag = AutoGenerateSeats.valueOf(req.getAutoGenerateSeats().trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new HttpBadRequest("autoGenerateSeats must be ON or OFF");
            }
        }

        // Company (nếu đổi), kiểm tra nếu đổi sang company khác mà gặp phải bus trùng tên từ trước
        BusCompany targetCompany = bus.getCompany();
        if (newCompanyId != null && !newCompanyId.equals(bus.getCompany().getId())) {
            targetCompany = busCompanyRepo.findById(newCompanyId)
                    .orElseThrow(() -> new HttpBadRequest("Bus company not found"));
        }

        String effectiveName = bus.getName();
        if (newName != null && !newName.isBlank()) {
            effectiveName = newName.trim().replaceAll("\\s+", " ");
        }

        boolean nameTaken = busRepo.existsByCompany_IdAndNameIgnoreCaseAndIdNot(
                targetCompany.getId(), effectiveName, bus.getId()
        );
        if (nameTaken) {
            throw new HttpBadRequest("Bus name already exists in the target company");
        }

        // unique biển số
        if (newPlate != null && !newPlate.equalsIgnoreCase(bus.getLicensePlate())
                && busRepo.existsByLicensePlateIgnoreCase(newPlate)) {
            throw new HttpBadRequest("License plate already exists");
        }

        if (newName != null) {
            boolean n = busRepo.existsByCompany_IdAndNameIgnoreCase(targetCompany.getId(), newName);
            if (n && !(newName.equalsIgnoreCase(bus.getName())
                    && targetCompany.getId().equals(bus.getCompany().getId()))) {
                throw new HttpBadRequest("Bus name already exists in this company");
            }
        }

        if (newName != null && !newName.isBlank()) bus.setName(newName);
        if (newPlate != null && !newPlate.isBlank()) bus.setLicensePlate(newPlate);
        if (req.getDescriptions() != null) {
            String d = req.getDescriptions().trim();
            bus.setDescriptions(d.isBlank() ? "Chưa có mô tả." : d);
        }
        if (!targetCompany.getId().equals(bus.getCompany().getId())) {
            bus.setCompany(targetCompany);
        }

        //  Capacity logic
        if (newCap != null && !newCap.equals(bus.getCapacity())) {
            if (newCap < 4 || newCap > 90) {
                throw new HttpBadRequest("Capacity must be between 4 and 90");
            }

            int oldCap = bus.getCapacity();
            int seatCount = (int) seatRepo.countByBus_Id(bus.getId());

            if (newCap > oldCap) {
                // ----- Tăng capacity -----
                if (flag == AutoGenerateSeats.ON) {
                    int need = newCap - seatCount; // bù theo số ghế thực tế hiện có
                    if (need > 0) {
                        appendSeatsAuto(bus, need); // S(max+1 ..)
                    }
                }
                // OFF hoặc null = không gen, chỉ tăng capacity
                bus.setCapacity(newCap);

            } else {
                // ----- Giảm capacity -----
                int delta = seatCount - newCap; // số ghế phải xoá để khớp capacity
                if (delta > 0) {
                    List<Seat> removable = findRemovableSeatsSorted(bus.getId());
                    if (removable.size() < delta) {
                        throw new HttpBadRequest(
                                "Cannot decrease capacity to " + newCap +
                                        ": not enough removable seats (some seats have tickets/are BOOKED).");
                    }
                    // xoá đúng delta ghế
                    List<Integer> delIds = removable.stream()
                            .limit(delta)
                            .map(Seat::getId)
                            .toList();
                    seatRepo.deleteAllByIdInBatch(delIds);
                }
                bus.setCapacity(newCap);
            }
        }

        Bus saved = busRepo.save(bus);
        return ApiResponse.success(mapToResponse(saved), "Update bus successfully");
    }

    @Override
    public ApiResponse<PaginationResponse<BusResponseDTO>> listBuses(
            int page, int size, String sort, String keyword, BusStatus status
    ) {
        validDisplayList.validPage(page, size, (int) busRepo.count());

        String sortDir = (sort == null || sort.isBlank()) ? "asc" : sort.trim().toLowerCase();
        validDisplayList.validSort(sortDir);

        Sort sortSpec = sortDir.equals("desc")
                ? Sort.by("createdAt").descending()
                : Sort.by("createdAt").ascending();

        Pageable pageable = PageRequest.of(page, size, sortSpec);

        if (!isAdmin()) {
            status = BusStatus.ENABLED;
        }

        Page<Bus> busPage;
        boolean hasKeyword = keyword != null && !keyword.isBlank();
        String kw = hasKeyword ? keyword.trim() : null;

        if (hasKeyword && status != null) {
            busPage = busRepo.findByNameContainingIgnoreCaseAndStatus(kw, status, pageable);
        } else if (hasKeyword) {
            busPage = busRepo.findByNameContainingIgnoreCase(kw, pageable);
        } else if (status != null) {
            busPage = busRepo.findByStatus(status, pageable);
        } else {
            busPage = busRepo.findAll(pageable);
        }

        List<BusResponseDTO> items = busPage.getContent()
                .stream()
                .map(this::mapToResponse)
                .toList();

        PaginationDTO pagination = PaginationDTO.builder()
                .currentPage(page)
                .pageSize(size)
                .totalPages(busPage.getTotalPages() == 0 ? 1 : busPage.getTotalPages())
                .totalItems(busPage.getTotalElements())
                .build();

        PaginationResponse<BusResponseDTO> result = PaginationResponse.<BusResponseDTO>builder()
                .items(items)
                .pagination(pagination)
                .build();

        return ApiResponse.success(result, "Bus list");
    }

    @Override
    public ApiResponse<Void> deleteBus(Integer id) {
        Bus bus = busRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Bus not found"));
        bus.setStatus(BusStatus.DISABLED);
        busRepo.save(bus);
        return ApiResponse.success(null, "Bus disabled successfully");
    }


    // helper ---------------------------------------------------------------------------------

    @Transactional
    protected void generateSeatsLinear(Bus bus, int capacity) {
        if (seatRepo.existsByBus_Id(bus.getId())) return;

        List<Seat> seats = new ArrayList<>(capacity);
        for (int i = 1; i <= capacity; i++) {
            Seat s = new Seat();
            s.setBus(bus);
            s.setSeatNumberName("S" + i);
            s.setSeatType(SeatType.STANDARD);
            s.setStatus(SeatStatus.AVAILABLE);
            s.setPriceForSeatType(100.0);
            seats.add(s);
        }

        seatRepo.saveAll(seats);

        // Validate đủ số ghế
        long count = seatRepo.countByBus_Id(bus.getId());
        if (count != capacity) {
            throw new RuntimeException("Generated seats mismatch capacity");
        }
    }

    private void appendSeatsAuto(Bus bus, int need) {
        if (need <= 0) return;

        Integer maxN = seatRepo.findMaxSNumber(bus.getId()); // có thể null
        int start = (maxN == null ? 0 : maxN) + 1;

        List<Seat> seats = new ArrayList<>(need);
        for (int i = 0; i < need; i++) {
            Seat s = new Seat();
            s.setBus(bus);
            s.setSeatNumberName("S" + (start + i));
            s.setSeatType(SeatType.STANDARD);
            s.setStatus(SeatStatus.AVAILABLE);
            s.setPriceForSeatType(100.0);
            seats.add(s);
        }
        seatRepo.saveAll(seats);
    }

    private List<Seat> findRemovableSeatsSorted(Integer busId) {
        List<Seat> all = seatRepo.findByBus_Id(busId);

        return all.stream()
                .filter(s -> s.getStatus() != SeatStatus.BOOKED)                 // tránh ghế đang BOOKED
                .filter(s -> s.getTickets() == null || s.getTickets().isEmpty()) // không có vé liên kết
                .sorted(Comparator
                        // ưu tiên S<number> lớn
                        .comparingInt((Seat s) -> parseSNumberOrMinusOne(s.getSeatNumberName())).reversed()
                        // fallback theo createdAt desc
                        .thenComparing(Seat::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder()))
                )
                .toList();
    }

    // Parse "S123" -> 123, còn lại -> -1 (để đẩy xuống cuối khi sort)
    private int parseSNumberOrMinusOne(String code) {
        if (code == null) return -1;
        String c = code.trim().toUpperCase();
        if (!c.startsWith("S")) return -1;
        try {
            return Integer.parseInt(c.substring(1));
        } catch (NumberFormatException e) {
            return -1;
        }
    }


    private BusResponseDTO mapToResponse(Bus bus) {
        return BusResponseDTO.builder()
                .id(bus.getId())
                .name(bus.getName())
                .companyName(bus.getCompany().getCompanyName())
                .descriptions(bus.getDescriptions())
                .licensePlate(bus.getLicensePlate())
                .capacity(bus.getCapacity())
                .status(bus.getStatus())
                .createdAt(bus.getCreatedAt())
                .updatedAt(bus.getUpdatedAt())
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
