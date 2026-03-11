package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.dto.request.schedule.CreateScheduleRequest;
import com.ra.base_spring_boot.dto.request.schedule.EmailTarget;
import com.ra.base_spring_boot.dto.request.schedule.UpdateScheduleRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.page.PaginationDTO;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.dto.response.route.RouteResponseDTO;
import com.ra.base_spring_boot.dto.response.schedule.ExportScheduleRow;
import com.ra.base_spring_boot.dto.response.schedule.ScheduleResponseDTO;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.model.entity.*;
import com.ra.base_spring_boot.model.enums.*;
import com.ra.base_spring_boot.repository.bus.BusCompanyStationRepo;
import com.ra.base_spring_boot.repository.bus.BusRepo;
import com.ra.base_spring_boot.repository.route.RouteRepo;
import com.ra.base_spring_boot.repository.schedule.ScheduleRepo;
import com.ra.base_spring_boot.repository.seat.SeatRepo;
import com.ra.base_spring_boot.repository.ticket.TicketRepo;
import com.ra.base_spring_boot.services.ScheduleService;
import com.ra.base_spring_boot.services.impl.auth.EmailService;
import com.ra.base_spring_boot.validate.ValidDisplayList;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.io.ByteArrayOutputStream;
import java.time.*;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;


@Service
@RequiredArgsConstructor
public class ScheduleServiceImpl implements ScheduleService {

    private static final long LEAD_MINUTES = 30;
    private final RouteRepo routeRepo;
    private final BusRepo busRepo;
    private final ScheduleRepo scheduleRepo;
    private final SeatRepo seatRepo;
    private final BusCompanyStationRepo companyStationRepo;
    private final ValidDisplayList validDisplayList;
    private final TicketRepo ticketRepo;
    private final EmailService emailService;

    @Override
    @Transactional
    public ApiResponse<ScheduleResponseDTO> create(CreateScheduleRequest req) {
        Route route = routeRepo.findById(req.getRouteId())
                .orElseThrow(() -> new HttpBadRequest("Route not found"));
        Bus bus = busRepo.findById(req.getBusId())
                .orElseThrow(() -> new HttpBadRequest("Bus not found"));

        validArgs(route, bus);

        // Time rules
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime departure = req.getDepartureTime();
        if (departure.isBefore(now.plusMinutes(LEAD_MINUTES))) {
            throw new HttpBadRequest("Departure time must be at least " + LEAD_MINUTES + " minutes from now");
        }
        Integer duration = route.getDuration();
        if (duration == null || duration <= 0) {
            throw new HttpBadRequest("Route duration must be positive");
        }
        LocalDateTime arrival = departure.plusMinutes(duration);
        if (!arrival.isAfter(departure)) {
            throw new HttpBadRequest("Arrival time must be after departure time");
        }

        //  Chống chồng chéo lịch cho cùng bus
        boolean overlap = scheduleRepo.existsOverlap(
                bus.getId(), departure, arrival, List.of(ScheduleStatus.OPEN)
        );
        if (overlap) {
            throw new HttpBadRequest("The bus has another schedule overlapping this time window");
        }

        //  Ghế
        long activeSeats = seatRepo.countByBus_IdAndStatusNot(bus.getId(), SeatStatus.DISABLED);
        int totalSeats = Math.toIntExact(activeSeats);
        int availableSeat = totalSeats;

        Schedule s = new Schedule();
        s.setRoute(route);
        s.setBus(bus);
        s.setDepartureTime(departure);
        s.setArrivalTime(arrival);
        s.setStatus(ScheduleStatus.OPEN);
        s.setTotalSeats(totalSeats);
        s.setAvailableSeat(availableSeat);

        try {
            Schedule saved = scheduleRepo.save(s);
            return ApiResponse.success(mapToResp(saved), "Create schedule successfully");
        } catch (DataIntegrityViolationException e) {

            throw new HttpBadRequest("This bus already has a schedule at the same departure time");
        }
    }

    @Override
    public byte[] exportSchedulesExcel(LocalDate from, LocalDate to) {
        Assert.notNull(from, "from must not be null");
        Assert.notNull(to, "to must not be null");
        if (from.isAfter(to)) {
            throw new HttpBadRequest("Start date must be before or equal to end date");
        }

        if (from.isBefore(LocalDate.now().minusYears(1))) {
            throw new HttpBadRequest("Start date cannot be more than 1 year ago");
        }

        if (to.isAfter(LocalDate.now().plusYears(1))) {
            throw new HttpBadRequest("End date cannot be more than 1 year in the future");
        }

        if (Duration.between(from.atStartOfDay(), to.atTime(LocalTime.MAX)).toDays() > 365) {
            throw new HttpBadRequest("Export time range cannot exceed 365 days");
        }

        LocalDateTime start = from.atStartOfDay();
        LocalDateTime end = to.atTime(LocalTime.MAX);

        List<ExportScheduleRow> rows = scheduleRepo.findExportRows(start, end);

        if (rows.isEmpty()) {
            throw new NoSuchElementException("No data to export in the selected time range");
        }

        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet("Schedules");

            CellStyle headerStyle = wb.createCellStyle();
            Font headerFont = wb.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);

            CellStyle dateTimeStyle = wb.createCellStyle();
            CreationHelper helper = wb.getCreationHelper();
            // Excel datetime format
            short df = helper.createDataFormat().getFormat("yyyy-mm-dd hh:mm");
            dateTimeStyle.setDataFormat(df);

            Row header = sheet.createRow(0);
            String[] headers = {"Route", "Company", "Departure Time"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int r = 1;
            for (ExportScheduleRow item : rows) {
                Row row = sheet.createRow(r++);
                row.createCell(0).setCellValue(item.getRouteName());
                row.createCell(1).setCellValue(item.getCompanyName());

                Cell timeCell = row.createCell(2);
                // default uses system default zone
                ZonedDateTime zdt = item.getDepartureTime().atZone(ZoneId.systemDefault());
                timeCell.setCellValue(java.util.Date.from(zdt.toInstant()));
                timeCell.setCellStyle(dateTimeStyle);
            }

            sheet.createFreezePane(0, 1);
            for (int i = 0; i < headers.length; i++) sheet.autoSizeColumn(i);

            wb.write(bos);
            return bos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Excel export failed", e);
        }
    }

    @Override
    public ApiResponse<PaginationResponse<ScheduleResponseDTO>> listSchedule(
            int page, int size, String sort, String keyword, ScheduleStatus status) {

        validDisplayList.validPage(page, size, (int) routeRepo.count());
        String sortDir = (sort == null || sort.isBlank()) ? "asc" : sort.trim().toLowerCase();
        validDisplayList.validSort(sortDir);

        Sort sortSpec = sortDir.equals("desc")
                ? Sort.by("createdAt").descending()
                : Sort.by("createdAt").ascending();

        Pageable pageable = PageRequest.of(page, size, sortSpec);

        Page<Schedule> schedulesPage;
        boolean hasKeyword = keyword != null && !keyword.isBlank();
        String kw = hasKeyword ? keyword.trim() : null;
        if (isAdmin()) {
            if (status != null) {
                schedulesPage = scheduleRepo.findByStatusAndKeyword(status, kw, pageable);
            } else {
                schedulesPage = scheduleRepo.findByKeyword(kw, pageable);
            }
        } else {

            List<ScheduleStatus> allowedStatuses = List.of(ScheduleStatus.OPEN, ScheduleStatus.CLOSED);
            if (status != null) {
                if (!allowedStatuses.contains(status)) {
                    throw new HttpBadRequest("You cannot view schedules with status " + status);
                }
                schedulesPage = scheduleRepo.findByStatusAndKeyword(status, kw, pageable);
            } else {
                schedulesPage = scheduleRepo.findByStatusesAndKeyword(allowedStatuses, kw, pageable);
            }
        }

        List<ScheduleResponseDTO> items = schedulesPage.getContent()
                .stream()
                .map(this::mapToResp)
                .toList();

        PaginationDTO pagination = PaginationDTO.builder()
                .currentPage(page)
                .pageSize(size)
                .totalPages(schedulesPage.getTotalPages() == 0 ? 1 : schedulesPage.getTotalPages())
                .totalItems(schedulesPage.getTotalElements())
                .build();

        PaginationResponse<ScheduleResponseDTO> result = PaginationResponse.<ScheduleResponseDTO>builder()
                .items(items)
                .pagination(pagination)
                .build();

        return ApiResponse.success(result, "Schedule list");
    }

    @Transactional
    @Override
    public ApiResponse<ScheduleResponseDTO> update(Integer id, UpdateScheduleRequest req) {
        Schedule s = scheduleRepo.findById(id).orElseThrow(() -> new NoSuchElementException("Schedule not found"));

        LocalDateTime now = LocalDateTime.now();
        boolean inTrip   = !now.isBefore(s.getDepartureTime()) && now.isBefore(s.getArrivalTime());
        boolean cutoff   = !now.isBefore(s.getDepartureTime().minusMinutes(LEAD_MINUTES));
        boolean finished =  now.isAfter(s.getArrivalTime());

        if (inTrip || cutoff || finished) {
            throw new HttpBadRequest("Unable to update: in flight / within 30 minutes of departure / completed.");
        }

        // Có vé nào chưa?
        boolean hasAnyTicket = ticketRepo.existsBySchedule_IdAndStatusIn(
                id, Set.of(TicketStatus.PENDING, TicketStatus.PAID, TicketStatus.COMPLETED)
        );

        boolean criticalTimeChange = false;

        //  Đổi route (chỉ khi chưa có vé)
        if (req.getRouteId() != null && !req.getRouteId().equals(s.getRoute().getId())) {
            if (hasAnyTicket) throw new HttpBadRequest("Không thể đổi tuyến (route) vì schedule đã có vé.");
            Route newRoute = routeRepo.findById(req.getRouteId()).orElseThrow(() -> new NoSuchElementException("Route not found"));
            // validate company phục vụ 2 bến như create
            validArgs(newRoute, s.getBus());
            s.setRoute(newRoute);

            // nếu user không truyền arrivalTime mới, mình sync theo duration route để khỏi lệch
            if (req.getDepartureTime() != null && req.getArrivalTime() == null) {
                Integer dur = requirePositive(newRoute.getDuration(), "Route duration must be positive");
                LocalDateTime newArr = req.getDepartureTime().plusMinutes(dur);
                s.setArrivalTime(newArr);
                criticalTimeChange = true;
            }
        }

        // ==== Đổi bus (chỉ khi chưa có vé)
        if (req.getBusId() != null && !req.getBusId().equals(s.getBus().getId())) {
            if (hasAnyTicket) throw new HttpBadRequest("Không thể đổi xe (bus) vì schedule đã có vé.");
            Bus newBus = busRepo.findById(req.getBusId()).orElseThrow(() -> new NoSuchElementException("Bus not found"));
            validArgs(s.getRoute(), newBus);
            s.setBus(newBus);

            // cập nhật seats theo bus mới (vì chưa có vé)
            long activeSeats = seatRepo.countByBus_IdAndStatusNot(newBus.getId(), SeatStatus.DISABLED);
            int cap = Math.toIntExact(activeSeats);
            s.setTotalSeats(cap);
            s.setAvailableSeat(cap);
        }

        // Đổi thời gian
        LocalDateTime newDep = s.getDepartureTime();
        LocalDateTime newArr = s.getArrivalTime();

        if (req.getDepartureTime() != null) {
            newDep = req.getDepartureTime();
            criticalTimeChange = true;
        }
        if (req.getArrivalTime() != null) {
            newArr = req.getArrivalTime();
            criticalTimeChange = true;
        }

        // Nếu chỉ đổi departure mà không truyền arrival → sync theo duration route để ổn định
        if (req.getDepartureTime() != null && req.getArrivalTime() == null) {
            Integer dur = requirePositive(s.getRoute().getDuration(), "Route duration must be positive");
            newArr = newDep.plusMinutes(dur);
        }

        // Validate thời gian hợp lệ
        if (!newArr.isAfter(newDep)) {
            throw new HttpBadRequest("Arrival time must be after departure time");
        }

        // Check chồng chéo khi đổi giờ (OPEN đụng OPEN)
        if (criticalTimeChange) {
            boolean overlap = scheduleRepo.existsOverlapExcluding(
                    s.getId(), s.getBus().getId(), newDep, newArr, List.of(ScheduleStatus.OPEN)
            );
            if (overlap) throw new HttpBadRequest("Thời gian mới bị chồng chéo với lịch trình khác của cùng xe.");
        }

        // Apply cuối
        s.setDepartureTime(newDep);
        s.setArrivalTime(newArr);

        Schedule saved = scheduleRepo.save(s);

        // Gửi mail nếu có vé PAID chưa khởi hành & có thay đổi critical về thời gian
        if (criticalTimeChange) {
            List<EmailTarget> recipients = ticketRepo.findPaidRecipientsForFutureDeparture(s.getId(), now);
            for (EmailTarget r : recipients) {
                try {
                    emailService.sendMail(
                            r.getEmail(),
                            "[Notice] Your schedule has been updated",
                            buildUpdateEmailContent(r.getFullName(), s, req.getReason())
                    );
                } catch (Exception ignore) {
                    throw new RuntimeException("Cannot send email!");
                }
            }
        }

        return ApiResponse.success(mapToResp(saved), "Schedule updated successfully");
    }


    @Transactional
    @Override
    public ApiResponse<Void> delete(Integer id,String reason) {
        Schedule s = scheduleRepo.findById(id).orElseThrow(() -> new NoSuchElementException("Schedule not found"));

        LocalDateTime now = LocalDateTime.now();
        boolean inTrip = !now.isBefore(s.getDepartureTime()) && now.isBefore(s.getArrivalTime());
        boolean cutoff = !now.isBefore(s.getDepartureTime().minusMinutes(LEAD_MINUTES));

        long paid = ticketRepo.countBySchedule_IdAndStatusIn(id, Set.of(TicketStatus.PAID));
        long any  = ticketRepo.countBySchedule_IdAndStatusIn(
                id, Set.of(TicketStatus.PENDING, TicketStatus.PAID, TicketStatus.COMPLETED)
        );

        // Không có vé nào -> hard delete
        if (any == 0) {
            scheduleRepo.delete(s);
            return ApiResponse.success(null, "Schedule deleted (hard) successfully");
        }

        // Có vé
        if (inTrip || (cutoff && paid > 0)) {
            throw new HttpBadRequest("Cannot be deleted/cancel: in flight or ≤ 30 minutes before departure time with paid ticket.");
        }

        // CANCEL (soft)
        s.setStatus(ScheduleStatus.CANCELLED);
        scheduleRepo.save(s);

        // Email cho khách đã thanh toán (chưa khởi hành)
        if (paid > 0) {
            List<EmailTarget> recipients = ticketRepo.findPaidRecipientsForFutureDeparture(s.getId(), now);
            for (EmailTarget r : recipients) {
                try {
                    emailService.sendMail(
                            r.getEmail(),
                            "[Notice] Your trip has been cancelled.",
                            buildCancelEmailContent(r.getFullName(), s, reason)
                    );
                } catch (Exception ignore) {  }
                throw new RuntimeException("Cannot send email!");
            }

        }


        return ApiResponse.success(null, "Schedule cancelled successfully");
    }


    @Override
    public ApiResponse<PaginationResponse<ScheduleResponseDTO>> searchSchedules(
            Integer fromStationId, Integer toStationId, LocalDate date,
            int page, int size, String sort
    ) {
        if (fromStationId == null || toStationId == null || date == null) {
            throw new HttpBadRequest("fromStationId, toStationId and date are required");
        }
        if (fromStationId.equals(toStationId)) {
            throw new HttpBadRequest("Pick-up and destination points cannot be the same");
        }

        validDisplayList.validPage(page, size, (int) scheduleRepo.count());
        String sortDir = (sort == null || sort.isBlank()) ? "asc" : sort.trim().toLowerCase();
        validDisplayList.validSort(sortDir);

        Sort sortSpec = sortDir.equals("desc")
                ? Sort.by("departureTime").descending()
                : Sort.by("departureTime").ascending();

        Pageable pageable = PageRequest.of(page, size, sortSpec);

        LocalDateTime from = date.atStartOfDay();
        LocalDateTime to = date.plusDays(1).atStartOfDay();

        Page<Schedule> schedulesPage = scheduleRepo.searchOpenByStationsAndDate(
                fromStationId, toStationId, from, to, pageable
        );

        List<ScheduleResponseDTO> items = schedulesPage.getContent()
                .stream()
                .map(this::mapToResp)
                .toList();

        PaginationDTO pagination = PaginationDTO.builder()
                .currentPage(page)
                .pageSize(size)
                .totalPages(schedulesPage.getTotalPages() == 0 ? 1 : schedulesPage.getTotalPages())
                .totalItems(schedulesPage.getTotalElements())
                .build();

        PaginationResponse<ScheduleResponseDTO> result = PaginationResponse.<ScheduleResponseDTO>builder()
                .items(items)
                .pagination(pagination)
                .build();

        return ApiResponse.success(result, "Search schedules ");
    }


    // helpers -----------------

    private void validArgs(Route route, Bus bus) {
        // trạng thái
        if (route.getStatus() != RouteStatus.ENABLED) {
            throw new HttpBadRequest("Route is not active");
        }
        if (bus.getStatus() != BusStatus.ENABLED) {
            throw new HttpBadRequest("Bus is not active");
        }
        BusCompany company = bus.getCompany();
        if (company == null || company.getStatus() != BusCompanyStatus.ENABLED) {
            throw new HttpBadRequest("Bus company is not active");
        }
        Station dep = route.getDepartureStation();
        Station arr = route.getArrivalStation();
        if (dep.getStatus() != StationStatus.ENABLED || arr.getStatus() != StationStatus.ENABLED) {
            throw new HttpBadRequest("Station is not active");
        }

        // company phải phục vụ cả 2 bến của route
        Integer cid = company.getId();
        boolean serveDep = companyStationRepo.existsByCompany_IdAndStation_Id(cid, dep.getId());
        boolean serveArr = companyStationRepo.existsByCompany_IdAndStation_Id(cid, arr.getId());
        if (!serveDep || !serveArr) {
            throw new HttpBadRequest("Company does not serve one of the route's stations");
        }
    }

    private ScheduleResponseDTO mapToResp(Schedule s) {
        ScheduleResponseDTO dto = new ScheduleResponseDTO();
        dto.setId(s.getId());
        dto.setRouteId(s.getRoute().getId());
        dto.setDepartureStationId(s.getRoute().getDepartureStation().getId());
        dto.setDepartureStationName(s.getRoute().getDepartureStation().getName());
        dto.setArrivalStationId(s.getRoute().getArrivalStation().getId());
        dto.setArrivalStationName(s.getRoute().getArrivalStation().getName());

        dto.setBusId(s.getBus().getId());
        dto.setBusName(s.getBus().getName());
        dto.setLicensePlate(s.getBus().getLicensePlate());
        dto.setCompanyId(s.getBus().getCompany().getId());
        dto.setCompanyName(s.getBus().getCompany().getCompanyName());

        dto.setDepartureTime(s.getDepartureTime());
        dto.setArrivalTime(s.getArrivalTime());
        dto.setDuration(s.getRoute().getDuration());
        dto.setDistance(s.getRoute().getDistance());
        dto.setRoutePrice(s.getRoute().getPrice());

        dto.setTotalSeats(s.getTotalSeats());
        dto.setAvailableSeat(s.getAvailableSeat());
        dto.setStatus(s.getStatus());
        return dto;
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

    private int requirePositive(Integer v, String msg) {
        if (v == null || v <= 0) throw new HttpBadRequest(msg);
        return v;
    }

    private String buildUpdateEmailContent(String fullName, Schedule s, String reason) {
        String routeName = s.getRoute().getDepartureStation().getName() + " → " + s.getRoute().getArrivalStation().getName();
        return """
            <p>Chào %s,</p>
            <p>Lịch trình của bạn đã được cập nhật:</p>
            <ul>
              <li><b>Tuyến:</b> %s</li>
              <li><b>Giờ khởi hành mới:</b> %s</li>
              <li><b>Giờ đến dự kiến mới:</b> %s</li>
              <li><b>Xe:</b> %s (%s)</li>
            </ul>
            %s
            <p>Nếu thay đổi gây bất tiện, vui lòng liên hệ CSKH để được hỗ trợ đổi chuyến/hủy vé theo chính sách.</p>
            <p>Trân trọng.</p>
            """.formatted(
                fullName,
                routeName,
                s.getDepartureTime(),
                s.getArrivalTime(),
                s.getBus().getName(), s.getBus().getLicensePlate(),
                (reason != null && !reason.isBlank()) ? "<p><b>Lý do:</b> " + reason + "</p>" : ""
        );
    }
    private String buildCancelEmailContent(String fullName, Schedule s, String reason) {
        String routeName = s.getRoute().getDepartureStation().getName() + " → " + s.getRoute().getArrivalStation().getName();
        return """
            <p>Chào %s,</p>
            <p>Rất tiếc, chuyến của bạn đã bị <b>hủy</b>:</p>
            <ul>
              <li><b>Tuyến:</b> %s</li>
              <li><b>Giờ khởi hành:</b> %s</li>
              <li><b>Xe:</b> %s (%s)</li>
            </ul>
            %s
            <p>Chúng tôi sẽ hỗ trợ hoàn tiền theo chính sách hiện hành. Vui lòng kiểm tra email thông báo tiếp theo.</p>
            <p>Xin lỗi vì sự bất tiện này.</p>
            """.formatted(
                fullName,
                routeName,
                s.getDepartureTime(),
                s.getBus().getName(), s.getBus().getLicensePlate(),
                (reason != null && !reason.isBlank()) ? "<p><b>Lý do:</b> " + reason + "</p>" : ""
        );
    }
}
