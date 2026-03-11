package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.dto.request.ticket.cancel.CancelByScheduleRequest;
import com.ra.base_spring_boot.dto.response.ticket.cancel.CancelByScheduleResponse;
import com.ra.base_spring_boot.dto.response.ticket.cancel.CancelledTicketDTO;
import com.ra.base_spring_boot.dto.request.ticket.cancel.EffectivePolicy;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.exception.HttpForbiden;
import com.ra.base_spring_boot.model.entity.*;
import com.ra.base_spring_boot.model.enums.*;
import com.ra.base_spring_boot.repository.account.AccountRepo;
import com.ra.base_spring_boot.repository.payment.PaymentRepo;
import com.ra.base_spring_boot.repository.policy.CancellationPolicyRepo;
import com.ra.base_spring_boot.repository.policy.PolicyAssignmentRepo;
import com.ra.base_spring_boot.repository.schedule.ScheduleRepo;
import com.ra.base_spring_boot.repository.ticket.*;
import com.ra.base_spring_boot.security.principle.AccountPrincipal;
import com.ra.base_spring_boot.services.CancellationService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class CancellationServiceImpl implements CancellationService {

    private final ScheduleRepo scheduleRepo;
    private final TicketHoldRepo ticketHoldRepo;
    private final TicketRepo ticketRepo;
    private final BookingOrderRepo bookingOrderRepo;
    private final BookingOrderItemRepo bookingOrderItemRepo;
    private final PaymentRepo paymentRepo;
    private final PolicyAssignmentRepo policyAssignmentRepo;
    private final AccountRepo accountRepo;
    private final TicketCancellationRepo ticketCancellationRepo;

    private static final int DEFAULT_CUTOFF_MIN = 30;

    @Override
    @Transactional
    public ApiResponse<CancelByScheduleResponse> cancelBySchedule(
            CancelByScheduleRequest req, AccountPrincipal principal) {

        Account actor = resolveAccount(principal);

        // xác định "chủ vé" theo rule:
        Integer targetAccountId = resolveTargetAccountId(req.getAccountId(), principal);
        Account targetAccount = accountRepo.findById(targetAccountId)
                .orElseThrow(() -> new HttpBadRequest("Account not found: " + targetAccountId));

        Schedule sch = scheduleRepo.findById(req.getScheduleId())
                .orElseThrow(() -> new HttpBadRequest("Schedule not found: " + req.getScheduleId()));

        LocalDateTime now = LocalDateTime.now();

        // Release toàn bộ holds còn sống của target cho schedule
        List<TicketHold> aliveHolds = ticketHoldRepo.findAliveByAccountAndSchedule(targetAccountId, sch.getId(), now);
        List<Integer> releasedHoldIds = releaseHolds(aliveHolds, principal, targetAccountId);

        //  Hủy tickets theo policy
        List<Ticket> tickets = ticketRepo.findByAccountAndScheduleForCancel(targetAccountId, sch.getId());
        EffectivePolicy policy = resolveEffectivePolicy(sch);
        List<CancelledTicketDTO> cancelled = cancelTicketsWithPolicy(
                tickets, sch, now, actor, targetAccount, principal, policy, req.getReason()
        );

        // Cập nhật order sau khi hủy vé
        updateOrdersAfterCancellation(cancelled);

        //  Build response
        CancelByScheduleResponse data = CancelByScheduleResponse.builder()
                .scheduleId(sch.getId())
                .accountId(targetAccountId)
                .releasedHoldIds(releasedHoldIds)
                .cancelledTickets(cancelled)
                .build();

        if (releasedHoldIds.isEmpty() && cancelled.isEmpty()) {
            throw new HttpBadRequest("Nothing to cancel for this schedule");
        }
        return ApiResponse.success(data, "Cancelled successfully");
    }

    // ===================== helpers

    private Integer resolveTargetAccountId(Integer reqAccountId, AccountPrincipal principal) {
        boolean isAdminOrMod = hasAdminOrMod(principal);
        if (reqAccountId != null) {
            if (!isAdminOrMod) throw new HttpForbiden("Only admin/mod can cancel for another account");
            return reqAccountId;
        }
        // user tự hủy cho chính mình
        if (principal == null || principal.getId() == null) throw new HttpBadRequest("Unauthenticated");
        return principal.getId();
    }

    private boolean hasAdminOrMod(AccountPrincipal p) {
        return p != null && (p.hasRole(RoleName.ROLE_ADMIN) || p.hasRole(RoleName.ROLE_MODERATOR));
    }

    private Account resolveAccount(AccountPrincipal principal) {
        if (principal == null || principal.getId() == null) throw new HttpBadRequest("Unauthenticated");
        Account acc = accountRepo.findById(principal.getId())
                .orElseThrow(() -> new HttpBadRequest("Account not found"));
        if (acc.getStatus() != AccountStatus.ACTIVE) throw new HttpBadRequest("Account is not active");
        return acc;
    }

    // --- release holds
    private List<Integer> releaseHolds(List<TicketHold> holds, AccountPrincipal actor, Integer targetAccountId) {
        if (holds.isEmpty()) return List.of();

        // quyền: owner hoặc admin/mod
        if (!hasAdminOrMod(actor) && !holds.stream().allMatch(h -> h.getAccount().getId().equals(targetAccountId))) {
            throw new HttpForbiden("Not allowed to cancel others' holds");
        }

        List<Integer> ids = holds.stream().map(TicketHold::getId).toList();
        ticketHoldRepo.deleteByIds(ids);
        return ids;
    }

    // --- policy selection: SCHEDULE -> COMPANY -> ROUTE -> GLOBAL
    private EffectivePolicy resolveEffectivePolicy(Schedule sch) {
        // SCHEDULE
        EffectivePolicy ep = findEffectiveByScope(PolicyScope.SCHEDULE, sch.getId());
        if (ep != null) return ep;

        // COMPANY
        ep = findEffectiveByScope(PolicyScope.COMPANY, sch.getBus().getCompany().getId());
        if (ep != null) return ep;

        // ROUTE
        ep = findEffectiveByScope(PolicyScope.ROUTE, sch.getRoute().getId());
        if (ep != null) return ep;

        // GLOBAL (targetId = null)
        ep = findEffectiveByScope(PolicyScope.GLOBAL, null);
        if (ep != null) return ep;

        return EffectivePolicy.builder()
                .enabled(false)
                .cutoffMinutes(DEFAULT_CUTOFF_MIN)
                .refundPercent(0.0)
                .build();
    }

    private EffectivePolicy findEffectiveByScope(PolicyScope scope, Integer targetId) {

        Optional<PolicyAssignment> assOpt = policyAssignmentRepo.findActiveAssignment(scope, targetId);
        if (assOpt.isEmpty()) return null;

        CancellationPolicy p = assOpt.get().getPolicy();
        if (p.getStatus() != CancellationPolicyStatus.ENABLED) return null;

        LocalDateTime now = LocalDateTime.now();
        if (p.getValidFrom() != null && now.isBefore(p.getValidFrom())) return null;
        if (p.getValidTo() != null && now.isAfter(p.getValidTo())) return null;

        return EffectivePolicy.builder()
                .enabled(true)
                .cutoffMinutes(p.getCancelTimeLimitMinutes() != null ? p.getCancelTimeLimitMinutes() : DEFAULT_CUTOFF_MIN)
                .refundPercent(p.getRefundPercentage() != null ? p.getRefundPercentage().doubleValue() : 0.0)
                .build();
    }


    private List<CancelledTicketDTO> cancelTicketsWithPolicy(
            List<Ticket> tickets,
            Schedule sch,
            LocalDateTime now,
            Account actor,           // người thực hiện hủy
            Account targetAccount,   // chủ vé
            AccountPrincipal principal,
            EffectivePolicy policy,
            String reason
    ) {
        if (tickets.isEmpty()) return List.of();

        boolean isAdminOrMod = hasAdminOrMod(principal);
        if (!isAdminOrMod && !tickets.stream().allMatch(t -> t.getAccount().getId().equals(targetAccount.getId()))) {
            throw new HttpForbiden("Not allowed to cancel others' tickets");
        }

        List<CancelledTicketDTO> out = new ArrayList<>();
        int cutoff = (policy != null ? policy.getCutoffMinutes() : DEFAULT_CUTOFF_MIN);

        for (Ticket t : tickets) {
            TicketStatus st = t.getStatus();

            // skip các trạng thái không hủy
            if (st == TicketStatus.CANCELLED || st == TicketStatus.REFUNDED || st == TicketStatus.EXPIRED) continue;
            if (st == TicketStatus.COMPLETED && !isAdminOrMod) continue;

            // sau giờ khởi hành: không cho user hủy; admin/mod cho phép (refund = 0)
            boolean afterDeparture = now.isAfter(t.getDepartureTime());
            if (afterDeparture && !isAdminOrMod) continue;

            // cutoff: sau (departure - cutoff) thì không cho user hủy
            boolean afterCutoffWindow = now.isAfter(t.getDepartureTime().minusMinutes(cutoff));
            if (afterCutoffWindow && !isAdminOrMod) continue;

            double refundAmount = 0.0;
            TicketStatus oldS = st;

            if (st == TicketStatus.PENDING) {
                // vé pending hủy không refund
                t.setStatus(TicketStatus.CANCELLED);
                ticketRepo.save(t);

                // ghi ticket_cancellation
                saveCancellation(t, actor, reasonOr("cancel pending ticket", reason), 0.0);

                out.add(CancelledTicketDTO.builder()
                        .ticketId(t.getId())
                        .price(t.getPrice())
                        .refundAmount(0.0)
                        .status(TicketStatus.CANCELLED)
                        .build());
                continue;
            }

            if (st == TicketStatus.PAID) {
                // tính refund
                double percent = (policy != null && policy.isEnabled()) ? policy.getRefundPercent() : 0.0;
                // nếu sau cutoff hoặc sau departure và user không phải admin => đã bị chặn ở trên
                // admin/mod vẫn có thể hủy nhưng refund = 0
                if (afterCutoffWindow || afterDeparture) percent = 0.0;

                refundAmount = round2(t.getPrice() * (percent / 100.0));

                // đổi ticket -> CANCELLED
                t.setStatus(TicketStatus.CANCELLED);
                ticketRepo.save(t);

                // ghi cancellation
                saveCancellation(t, actor, reasonOr(
                        refundAmount > 0 ? "refund according to policy" : "no refund by policy",
                        reason
                ), refundAmount);

                // cập nhật payment liên quan
                updatePaymentsForTicket(t, refundAmount);

                out.add(CancelledTicketDTO.builder()
                        .ticketId(t.getId())
                        .price(t.getPrice())
                        .refundAmount(refundAmount)
                        .status(TicketStatus.CANCELLED)
                        .build());
            }
        }
        return out;
    }

    private void saveCancellation(Ticket t, Account actor, String reason, double refundAmount) {
        if (t.getCancellation() != null) return;

        TicketCancellation c = new TicketCancellation();
        c.setTicket(t);
        c.setCanceledBy(actor); // FK account
        c.setReason(reason);
        c.setRefundAmount(refundAmount);
        ticketCancellationRepo.save(c);
    }

    // cập nhật payment:
    // - nếu refundAmount > 0 => mark một (hoặc nhiều) payment liên quan thành REFUNDED
    // - nếu refundAmount = 0 => không đổi payment
    private void updatePaymentsForTicket(Ticket t, double refundAmount) {
        if (refundAmount <= 0) return;

        // payment trực tiếp gắn ticket
        List<Payment> direct = paymentRepo.findByTicketId(t.getId());

        //  payment gắn order chứa ticket
        List<Payment> viaOrder = new ArrayList<>();
        if (t.getOrderItems() != null && !t.getOrderItems().isEmpty()) {
            Set<Integer> orderIds = t.getOrderItems().stream()
                    .map(i -> i.getOrder().getId()).collect(Collectors.toSet());
            if (!orderIds.isEmpty()) {
                viaOrder = paymentRepo.findByOrderIds(orderIds);
            }
        }

        // merge & update
        Stream.concat(direct.stream(), viaOrder.stream())
                .distinct()
                .forEach(p -> {
                    // chỉ chuyển sang REFUNDED nếu đang COMPLETED
                    // theo rule đã chốt: có refund => REFUNDED
                    p.setStatus(PaymentStatus.REFUNDED);
                    paymentRepo.save(p);
                });
    }

    // Sau khi hủy các ticket, cập nhật trạng thái order:
    // - nếu tất cả tickets của order đã CANCELLED/REFUNDED:
    //    + nếu có bất kỳ ticket refundAmount > 0 => REFUNDED
    //    + ngược lại => CANCELLED
    // - nếu còn ticket PAID => giữ PAID
    private void updateOrdersAfterCancellation(List<CancelledTicketDTO> cancelled) {
        if (cancelled == null || cancelled.isEmpty()) return;

        Set<Integer> canceledTicketIds = cancelled.stream()
                .map(CancelledTicketDTO::getTicketId).collect(Collectors.toSet());

        // tìm các order có chứa những ticket này
        List<BookingOrder> affectedOrders = bookingOrderRepo.findOrdersByAnyTicketIds(canceledTicketIds);
        if (affectedOrders.isEmpty()) return;

        // map ticketId -> refundAmount để quyết định order status
        Map<Integer, Double> refundByTicketId = cancelled.stream()
                .collect(Collectors.toMap(CancelledTicketDTO::getTicketId, CancelledTicketDTO::getRefundAmount));

        for (BookingOrder order : affectedOrders) {
            List<BookingOrderItem> items = bookingOrderItemRepo.findByOrderId(order.getId());
            boolean allCancelledOrRefunded = true;
            boolean anyRefunded = false;

            for (BookingOrderItem it : items) {
                TicketStatus ts = it.getTicket().getStatus();
                if (ts != TicketStatus.CANCELLED && ts != TicketStatus.REFUNDED) {
                    allCancelledOrRefunded = false; // vẫn còn vé PAID
                }
                Double r = refundByTicketId.get(it.getTicket().getId());
                if (r != null && r > 0) anyRefunded = true;
            }

            if (allCancelledOrRefunded) {
                order.setStatus(anyRefunded ? OrderStatus.REFUNDED : OrderStatus.CANCELLED);
                bookingOrderRepo.save(order);
            } else {
                // còn vé PAID → giữ nguyên
            }
        }
    }

    private String reasonOr(String def, String given) {
        return (given != null && !given.isBlank()) ? given : def;
    }

    private double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
