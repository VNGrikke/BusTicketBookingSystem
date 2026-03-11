package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.order.BookingOrderResponseDTO;
import com.ra.base_spring_boot.dto.response.page.PaginationDTO;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.dto.response.ticket.pay.InvoiceDTO;
import com.ra.base_spring_boot.dto.response.ticket.pay.InvoiceLineDTO;
import com.ra.base_spring_boot.model.entity.BookingOrder;
import com.ra.base_spring_boot.model.entity.Route;
import com.ra.base_spring_boot.model.entity.Schedule;
import com.ra.base_spring_boot.model.entity.Ticket;
import com.ra.base_spring_boot.model.enums.TicketStatus;
import com.ra.base_spring_boot.repository.ticket.BookingOrderRepo;
import com.ra.base_spring_boot.security.principle.AccountPrincipal;
import com.ra.base_spring_boot.services.BookingOrderService;
import com.ra.base_spring_boot.validate.ValidDisplayList;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingOrderServiceImpl implements BookingOrderService {

    private final BookingOrderRepo bookingOrderRepo;
    private final ValidDisplayList validDisplayList;

    @Override
    public ApiResponse<PaginationResponse<BookingOrderResponseDTO>> listOrders(
            int page, int size, String sort, String keyword, Integer companyId, TicketStatus ticketStatus
    ) {
        // validate
        validDisplayList.validPage(page, size, 1); // count thật sẽ tính sau
        String sortDir = (sort == null || sort.isBlank()) ? "asc" : sort.trim().toLowerCase();
        validDisplayList.validSort(sortDir);
        Pageable pageable = PageRequest.of(page, size); // sort dùng ở repo query

        boolean admin = isAdmin();
        Integer accountId = admin ? null : currentAccountId();

        //  Tập ID theo scope
        List<Integer> ids = admin
                ? bookingOrderRepo.findAllIds()
                : bookingOrderRepo.findIdsByAccount(accountId);
        if (ids.isEmpty()) return emptyPage(page, size);

        // Intersect dần theo filter
        if (keyword != null && !keyword.isBlank()) {
            Set<Integer> s = new HashSet<>(bookingOrderRepo.findIdsByKeyword(keyword.trim()));
            ids.removeIf(id -> !s.contains(id));
            if (ids.isEmpty()) return emptyPage(page, size);
        }
        if (companyId != null) {
            Set<Integer> s = new HashSet<>(bookingOrderRepo.findIdsByCompany(companyId));
            ids.removeIf(id -> !s.contains(id));
            if (ids.isEmpty()) return emptyPage(page, size);
        }
        if (ticketStatus != null) {
            Set<Integer> s = new HashSet<>(bookingOrderRepo.findIdsByTicketStatus(ticketStatus));
            ids.removeIf(id -> !s.contains(id));
            if (ids.isEmpty()) return emptyPage(page, size);
        }

        //  Tổng số item sau filter
        long total = bookingOrderRepo.countByIdIn(ids);

        //  Lấy id của TRANG hiện tại theo createdAt asc/desc
        List<Integer> pageIds = sortDir.equals("desc")
                ? bookingOrderRepo.pageIdsDesc(ids, pageable)
                : bookingOrderRepo.pageIdsAsc(ids, pageable);

        if (pageIds.isEmpty()) return pageMeta(page, size, total, List.of(), ticketStatus);

        //  Nạp chi tiết bằng fetch join
        List<BookingOrder> data = bookingOrderRepo.fetchGraphByIds(pageIds);

        // giữ thứ tự y hệt pageIds
        Map<Integer, BookingOrder> map = data.stream().collect(Collectors.toMap(BookingOrder::getId, x -> x));
        List<BookingOrder> ordered = pageIds.stream().map(map::get).filter(Objects::nonNull).toList();

        return pageMeta(page, size, total, ordered, ticketStatus);
    }

    // helpers---------

    private ApiResponse<PaginationResponse<BookingOrderResponseDTO>> pageMeta(
            int page, int size, long totalItems, List<BookingOrder> content, TicketStatus filterTicketStatus
    ) {
        int totalPages = (int) Math.ceil(totalItems / (double) size);
        if (totalPages == 0) totalPages = 1;

        List<BookingOrderResponseDTO> items = content.stream()
                .map(o -> mapToResp(o, filterTicketStatus))
                .toList();

        PaginationResponse<BookingOrderResponseDTO> result = PaginationResponse.<BookingOrderResponseDTO>builder()
                .items(items)
                .pagination(PaginationDTO.builder()
                        .currentPage(page)
                        .pageSize(size)
                        .totalPages(totalPages)
                        .totalItems(totalItems)
                        .build())
                .build();

        return ApiResponse.success(result, "Order list");
    }

    private ApiResponse<PaginationResponse<BookingOrderResponseDTO>> emptyPage(int page, int size) {
        return ApiResponse.success(
                PaginationResponse.<BookingOrderResponseDTO>builder()
                        .items(List.of())
                        .pagination(PaginationDTO.builder()
                                .currentPage(page)
                                .pageSize(size)
                                .totalPages(1)
                                .totalItems(0)
                                .build())
                        .build(),
                "Order list"
        );
    }

    private BookingOrderResponseDTO mapToResp(BookingOrder o, TicketStatus filterTicketStatus) {
        List<InvoiceLineDTO> lines = o.getItems().stream()
                .filter(it -> filterTicketStatus == null || it.getTicket().getStatus() == filterTicketStatus)
                .map(it -> {
                    Ticket t = it.getTicket();
                    Schedule s = t.getSchedule();
                    Route r = s.getRoute();

                    String dep = r.getDepartureStation().getName();
                    String arr = r.getArrivalStation().getName();
                    String seat = t.getSeat().getSeatNumberName();
                    String time = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy").format(t.getDepartureTime());

                    return InvoiceLineDTO.builder()
                            .ticketId(t.getId())
                            .description(seat + " — Tuyến " + dep + "→" + arr + " — " + time)
                            .unitPrice(it.getAmount())
                            .quantity(1)
                            .amount(it.getAmount())
                            .build();
                })
                .toList();

        double subtotal = lines.stream().mapToDouble(l -> l.getAmount() != null ? l.getAmount() : 0.0).sum();

        return BookingOrderResponseDTO.builder()
                .id(o.getId())
                .orderCode(o.getOrderCode())
                .createdAt(o.getCreatedAt())
                .status(o.getStatus())
                .totalAmount(o.getTotalAmount())
                .invoice(InvoiceDTO.builder()
                        .invoiceCode("INV-" + o.getOrderCode())
                        .subtotal(subtotal)
                        .tax(0.0)
                        .total(subtotal)
                        .lines(lines)
                        .build())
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

    private Integer currentAccountId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return null;
        Object p = auth.getPrincipal();
        if (p instanceof AccountPrincipal ap) return ap.getAccount().getId();
        return null;
    }
}
