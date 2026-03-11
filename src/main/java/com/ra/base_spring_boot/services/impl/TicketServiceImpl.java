package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.dto.request.ticket.hold.BookingTicketRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.ticket.hold.BookingHoldResponseDTO;
import com.ra.base_spring_boot.dto.response.ticket.hold.HoldResponseDTO;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.model.entity.*;
import com.ra.base_spring_boot.model.enums.*;
import com.ra.base_spring_boot.repository.account.AccountRepo;
import com.ra.base_spring_boot.repository.schedule.ScheduleRepo;
import com.ra.base_spring_boot.repository.seat.SeatRepo;
import com.ra.base_spring_boot.repository.ticket.*;
import com.ra.base_spring_boot.security.principle.AccountPrincipal;
import com.ra.base_spring_boot.services.TicketService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class TicketServiceImpl implements TicketService {

    private final ScheduleRepo scheduleRepo;
    private final SeatRepo seatRepo;
    private final TicketRepo ticketRepo;
    private final AccountRepo accountRepo;
    private final TicketHoldRepo ticketHoldRepo;

    private static final int CUT_OFF_MIN = 30; // phút trước giờ chạy
    private static final int PAYMENT_TTL = 10;
    private static final int LIMIT_TO_BOOK = 6;

    @Override
    @Transactional
    public ApiResponse<BookingHoldResponseDTO> book(BookingTicketRequest req, AccountPrincipal principal) {
        // kiểm tra tài khoản đủ điều kiện để đặt vé không
        Account account = resolveAccount(principal);

        // kiểm tra lịch trình
        Schedule schedule = scheduleRepo.findOpenById(req.getScheduleId()).orElseThrow(() -> new NoSuchElementException("Cannot find schedule with id = " + req.getScheduleId()));

        LocalDateTime now = LocalDateTime.now();

        if (!schedule.getDepartureTime().isAfter(now)) {
            throw new HttpBadRequest("Cannot booking because this schedule already departed");
        }

        // dọn giữ ghế hết hạn
        ticketHoldRepo.deleteExpired(now);

        // cutoff/ttl
        LocalDateTime cutoffAt  = schedule.getDepartureTime().minusMinutes(CUT_OFF_MIN);
        LocalDateTime candidate = now.plusMinutes(PAYMENT_TTL);
        LocalDateTime expiresAt = candidate.isBefore(cutoffAt) ? candidate : cutoffAt;

        if (!expiresAt.isAfter(now.plusSeconds(60))) {
            throw new HttpBadRequest("Not enough time to complete booking before cutoff");
        }
        if (!now.isBefore(schedule.getDepartureTime().minusMinutes(CUT_OFF_MIN))) {
            throw new HttpBadRequest("Booking closed (cutoff reached)");
        }

        // kiểm tra ghế
        if (req.getSeatIds() == null || req.getSeatIds().isEmpty()) {
            throw new HttpBadRequest("Seat list is empty");
        }

        for (Integer seatId : req.getSeatIds()) {
            // ghế đó có bị dísabled không?
            if (!seatRepo.isSeatUsableOnBus(seatId, schedule.getBus().getId())) {
                throw new HttpBadRequest("Seat " + seatId + " not available on this bus");
            }

            // ghế đó đã được đặt chưa?
            if (ticketRepo.existsPaid(schedule.getId(), seatId)) {
                throw new HttpBadRequest("Seat " + seatId + " already sold");
            }

            
            // ghế đang được giữ bởi người khác (hold còn sống) không?
            if (ticketHoldRepo.existsAliveHold(schedule.getId(), seatId,now)) {

                throw new HttpBadRequest("Seat " + seatId + " is being held");
            }

        }

        // khi đặt nhiều ghế không được đặt trùng ghế
        Set<Integer> uniq = new HashSet<>(req.getSeatIds());
        if (uniq.size() != req.getSeatIds().size()) {
            throw new HttpBadRequest("Duplicated seatIds in request");
        }

        // giới hạn ghế có thể đặt / 1 account
         long alive = ticketHoldRepo.countAliveHoldByAccountAndSchedule(account.getId(), schedule.getId(), now);
         if (alive + req.getSeatIds().size() > LIMIT_TO_BOOK) throw new HttpBadRequest("You can hold at most " + LIMIT_TO_BOOK + " seats on this schedule");


        List<TicketHold> holds = new ArrayList<>();
        for (Integer seatId : req.getSeatIds()) {
            Seat seat = seatRepo.findById(seatId)
                    .orElseThrow(() -> new HttpBadRequest("Seat not found: " + seatId));

            TicketHold hold = new TicketHold();
            hold.setSchedule(schedule);
            hold.setSeat(seat);
            hold.setAccount(account);
            hold.setExpiresAt(expiresAt);
            try {
                hold = ticketHoldRepo.save(hold);
            } catch (DataIntegrityViolationException e) {
                // trường hợp 2 request song song cùng giữ ghế này
                throw new HttpBadRequest("Seat " + seatId + " was just held by someone else");
            }
            holds.add(hold);
        }


        List<HoldResponseDTO> holdDtos = holds.stream().map(h ->
                HoldResponseDTO.builder()
                        .holdId(h.getId())
                        .scheduleId(schedule.getId())
                        .seatId(h.getSeat().getId())
                        .seatNumber(h.getSeat().getSeatNumberName())
                        .price(h.getSeat().getPriceForSeatType())
                        .expiresAt(h.getExpiresAt())
                        .build()
        ).toList();
        BookingHoldResponseDTO data = BookingHoldResponseDTO.builder()
                .holds(holdDtos)
                .build();

        return ApiResponse.success(data, "Booking created");
    }

    // ===== helpers =====q

    private Account resolveAccount(AccountPrincipal principal) {
        if (principal == null) throw new HttpBadRequest("Unauthenticated");
        Integer accountId = principal.getId();
        if (accountId == null) throw new HttpBadRequest("Unauthenticated");


        Account account = accountRepo.findById(accountId)
                .orElseThrow(() -> new HttpBadRequest("Account not found"));

        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new HttpBadRequest("Account is not active");
        }

        return account;
    }



}
