package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.dto.request.ticket.pay.CreatePaymentByScheduleRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.ticket.pay.*;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.model.entity.*;
import com.ra.base_spring_boot.model.enums.*;
import com.ra.base_spring_boot.repository.account.AccountRepo;
import com.ra.base_spring_boot.repository.payment.PaymentRepo;
import com.ra.base_spring_boot.repository.paymentProvider.PaymentProviderRepository;
import com.ra.base_spring_boot.repository.schedule.ScheduleRepo;
import com.ra.base_spring_boot.repository.ticket.*;
import com.ra.base_spring_boot.security.principle.AccountPrincipal;
import com.ra.base_spring_boot.services.PaymentService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {
    private final ScheduleRepo scheduleRepo;
    private final TicketHoldRepo ticketHoldRepo;
    private final TicketRepo ticketRepo;
    private final PaymentRepo paymentRepo;
    private final PaymentProviderRepository providerRepo;
    private final TicketSnapshotRepo ticketSnapshotRepo;
    private final AccountRepo accountRepo;

    private static final int CUT_OFF_MIN = 30;
    private final BookingOrderRepo bookingOrderRepo;
    private final BookingOrderItemRepo bookingOrderItemRepo;

    // thanh toán online
    @Transactional
    @Override
    public ApiResponse<CreatePaymentByScheduleResponse> createPaymentBySchedule(
            CreatePaymentByScheduleRequest req, AccountPrincipal principal) {

        Account account = resolveAccount(principal);
        // kiểm tra paymentprovider
        PaymentProvider provider = providerRepo.findEnabledById(req.getPaymentProviderId())
                .orElseThrow(() -> new HttpBadRequest("Payment provider not enabled"));

        //  Lấy schedule + check cutoff
        Schedule sch = requireOpenSchedule(req.getScheduleId());

        LocalDateTime now = LocalDateTime.now();

        LocalDateTime cutoffAt = sch.getDepartureTime().minusMinutes(CUT_OFF_MIN);
        if (!now.isBefore(cutoffAt)) {
            throw new HttpBadRequest("Booking closed (cutoff reached)");
        }

        //  Lấy holds alive của user cho schedule
        List<TicketHold> aliveHolds = ticketHoldRepo.findAliveByAccountAndSchedule(account.getId(), sch.getId(), now);
        if (aliveHolds.isEmpty()) throw new HttpBadRequest("No alive holds to pay for this schedule");



        // Chốt danh sách ghế & double-check chưa bị bán
        List<Integer> seatIds = aliveHolds.stream().map(h -> h.getSeat().getId()).toList();
        for (Integer seatId : seatIds) {
            if (ticketRepo.existsPaid(sch.getId(), seatId)) {
                throw new HttpBadRequest("Seat " + seatId + " already sold");
            }
        }

        // Tính số tiền
        double totalAmount = aliveHolds.stream()
                .mapToDouble(h -> h.getSeat().getPriceForSeatType())
                .sum();

        //  Build reservation DTO (cho cả hai nhánh)
        ReservationDTO reservation = ReservationDTO.builder()
                .scheduleId(sch.getId())
                .routeName(sch.getRoute().getDepartureStation().getName() + " -> " + sch.getRoute().getArrivalStation().getName())
                .departureTime(sch.getDepartureTime())
                .arrivalTime(sch.getArrivalTime())
                .holdsExpireAtMin(aliveHolds.stream().map(TicketHold::getExpiresAt).min(LocalDateTime::compareTo).orElse(null))
                .seats(aliveHolds.stream().map(h -> ReservedSeatDTO.builder()
                        .holdId(h.getId())
                        .seatId(h.getSeat().getId())
                        .seatNumber(h.getSeat().getSeatNumberName())
                        .price(h.getSeat().getPriceForSeatType())
                        .build()).toList())
                .build();


        // Payment = COMPLETED
        Payment payment = new Payment();
        payment.setPaymentMethod(PaymentMethod.ONLINE);
        payment.setAmount(totalAmount);
        payment.setStatus(PaymentStatus.COMPLETED);
        payment.setPaymentProvider(provider);
        payment.setAccount(account);
        payment = paymentRepo.save(payment);

        // Convert holds -> tickets (PAID) + snapshot
        List<Ticket> createdTickets = new ArrayList<>(aliveHolds.size());
        List<TicketSnapshot> snapshots = new ArrayList<>(aliveHolds.size());

        for (TicketHold h : aliveHolds) {
            Seat seat = h.getSeat();

            Ticket t = new Ticket();
            t.setSchedule(sch);
            t.setSeat(seat);
            t.setAccount(account);
            t.setDepartureTime(sch.getDepartureTime());
            t.setArrivalTime(sch.getArrivalTime());
            t.setSeatType(seat.getSeatType());
            t.setPrice(seat.getPriceForSeatType());
            t.setStatus(TicketStatus.PAID);
            t = ticketRepo.save(t);
            createdTickets.add(t);

            TicketSnapshot snap = new TicketSnapshot();
            snap.setTicket(t);
            snap.setRouteIdSnapshot(sch.getRoute().getId());
            snap.setCompanyIdSnapshot(sch.getBus().getCompany().getId());
            snap.setBusIdSnapshot(sch.getBus().getId());
            snap.setSeatNumberSnapshot(seat.getSeatNumberName());
            snap.setDepartureStationIdSnapshot(sch.getRoute().getDepartureStation().getId());
            snap.setArrivalStationIdSnapshot(sch.getRoute().getArrivalStation().getId());
            snap.setPriceSnapshot(t.getPrice());
            snapshots.add(snap);
        }
        ticketSnapshotRepo.saveAll(snapshots);

        BookingOrder order = new BookingOrder();
        order.setAccount(account);
        order.setStatus(OrderStatus.PAID);
        order.setTotalAmount(totalAmount);
        order.setOrderCode(genOrderCode(account.getId()));
        order = bookingOrderRepo.save(order);

        // Tạo items cho từng ticket
        for (Ticket t : createdTickets) {
            BookingOrderItem it = new BookingOrderItem();
            it.setOrder(order);
            it.setTicket(t);
            it.setAmount(t.getPrice());
            bookingOrderItemRepo.save(it);
        }

        // Link vào payment
        payment.setOrder(order);
        paymentRepo.save(payment);

        // Xóa holds đã convert
        ticketHoldRepo.deleteByIds(aliveHolds.stream().map(TicketHold::getId).toList());

        // chuyển trạng thái ghế

        // Build payment summary
        PaymentSummaryDTO paySummary = PaymentSummaryDTO.builder()
                .paymentId(payment.getId())
                .paymentCode("PAY-" + payment.getId())
                .status(payment.getStatus()) // COMPLETED
                .totalAmount(payment.getAmount())
                .orderId(order.getId())
                .orderCode(order.getOrderCode())
                .providerId(provider.getId())
                .build();

        // Build tickets DTO (dựa trên snapshot)
        Map<Integer, TicketSnapshot> snapByTicket = snapshots.stream()
                .collect(Collectors.toMap(s -> s.getTicket().getId(), s -> s));

        List<TicketDTO> ticketDtos = createdTickets.stream().map(t -> {
            TicketSnapshot s = snapByTicket.get(t.getId());
            return TicketDTO.builder()
                    .ticketId(t.getId())
                    .scheduleId(t.getSchedule().getId())
                    .seatId(t.getSeat().getId())
                    .seatNumber(s.getSeatNumberSnapshot())
                    .price(s.getPriceSnapshot())
                    .status(t.getStatus())
                    .build();
        }).toList();

        // Invoice DTO
        InvoiceDTO invoice = InvoiceDTO.builder()
                .invoiceCode("INV-PAY-" + payment.getId())
                .subtotal(payment.getAmount())
                .tax(0.0)
                .total(payment.getAmount())
                .lines(ticketDtos.stream().map(td -> {
                    String desc = "Seat " + td.getSeatNumber() + " — " +
                            reservation.getRouteName() + " — " +
                            reservation.getDepartureTime();
                    return InvoiceLineDTO.builder()
                            .ticketId(td.getTicketId())
                            .description(desc)
                            .unitPrice(td.getPrice())
                            .quantity(1)
                            .amount(td.getPrice())
                            .build();
                }).toList())
                .build();

        CreatePaymentByScheduleResponse resp = CreatePaymentByScheduleResponse.builder()
                .method(PaymentMethod.ONLINE)
                .payment(paySummary)
                .reservation(reservation)
                .tickets(ticketDtos)
                .invoice(invoice)
                .build();

        return ApiResponse.success(resp, "Payment completed, tickets issued");

    }


    // ===== helpers =====

    private Account resolveAccount(AccountPrincipal principal) {
        if (principal == null || principal.getId() == null) throw new HttpBadRequest("Unauthenticated");
        Account acc = accountRepo.findById(principal.getId())
                .orElseThrow(() -> new HttpBadRequest("Account not found"));
        if (acc.getStatus() != AccountStatus.ACTIVE) throw new HttpBadRequest("Account is not active. Please active your account to use our services!");
        return acc;
    }

    private String genOrderCode(Integer accountId) {
        return "ORD-" + accountId + "-" + System.currentTimeMillis();
    }

    private Schedule requireOpenSchedule(Integer scheduleId){
        return  scheduleRepo.findOpenById(scheduleId)
                .orElseThrow(() -> new HttpBadRequest("Schedule not open or not found: " + scheduleId ));
    }


}
