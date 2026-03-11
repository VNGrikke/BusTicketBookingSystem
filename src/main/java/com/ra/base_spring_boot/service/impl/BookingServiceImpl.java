package com.ra.base_spring_boot.service.impl;

import com.ra.base_spring_boot.dto.req.BookTicketRequest;
import com.ra.base_spring_boot.dto.req.CancelTicketRequest;
import com.ra.base_spring_boot.dto.resp.TicketResponseDTO;
import com.ra.base_spring_boot.model.entity.*;
import com.ra.base_spring_boot.model.enums.PaymentStatus;
import com.ra.base_spring_boot.model.enums.RoleName;
import com.ra.base_spring_boot.model.enums.TicketStatus;
import com.ra.base_spring_boot.repository.*;
import com.ra.base_spring_boot.security.principle.AccountPrincipal;
import com.ra.base_spring_boot.security.principle.CustomAccountDetailsService;
import com.ra.base_spring_boot.service.BookingService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final TicketRepository ticketRepository;
    private final TicketCancellationRepository ticketCancellationRepository;
    private final ScheduleRepository scheduleRepository;
    private final SeatRepository seatRepository;
    private final CancellationPolicyRepository cancellationPolicyRepository;
    private final PaymentProviderRepository paymentProviderRepository;
    private final PaymentRepository paymentRepository;

    @Override
    @Transactional
    public TicketResponseDTO bookTicket(BookTicketRequest request) {

        Account currentUser = getCurrentUser();


        // Check ghế đã được đặt cho schedule chưa (chỉ tính BOOKED)
        if (ticketRepository.existsBookedByScheduleAndSeat(request.getScheduleId(), request.getSeatId())) {
            throw new IllegalStateException("Ghế này đã được đặt cho lịch trình này");
        }

        Schedule schedule = scheduleRepository.findById(request.getScheduleId())
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy lịch trình"));

        Seat seat = seatRepository.findById(request.getSeatId())
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy ghế"));

        // Anti-spam: nếu người này vừa hủy chính GHẾ này trong vòng 10 phút cho cùng SCHEDULE
        LocalDateTime blockUntil = LocalDateTime.now().minusMinutes(10);
        boolean recentlyCanceled = ticketCancellationRepository
                .existsByCanceledBy_IdAndTicket_Seat_IdAndTicket_Schedule_IdAndCanceledAtAfter(
                        currentUser.getId(),
                        request.getSeatId(),
                        request.getScheduleId(),
                        blockUntil
                );
        if (recentlyCanceled) {
            throw new IllegalStateException("Bạn vừa hủy ghế này, vui lòng đợi 10 phút trước khi đặt lại");
        }

        // Tạo vé
        Ticket ticket = new Ticket();
        ticket.setSchedule(schedule);
        ticket.setSeat(seat);
        ticket.setDepartureTime(schedule.getDepartureTime());
        ticket.setArrivalTime(schedule.getArrivalTime());
        ticket.setSeatType(seat.getSeatType());
        ticket.setPrice(seat.getPriceForSeatType());
        ticket.setStatus(TicketStatus.PENDING);
        ticket.setAccount(currentUser);
        ticket = ticketRepository.save(ticket);

        // Tùy chọn: tạo Payment PENDING khi đặt vé
        if (request.isCreatePendingPayment()) {
            if (request.getPaymentMethod() == null || request.getPaymentProviderId() == null) {
                throw new IllegalArgumentException("Thiếu paymentMethod hoặc paymentProviderId");
            }
            PaymentProvider provider = paymentProviderRepository.findById(request.getPaymentProviderId())
                    .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy Payment Provider"));

            Payment payment = new Payment();
            payment.setPaymentProvider(provider);
            payment.setAccount(currentUser);
            payment.setTicket(ticket);
            payment.setPaymentMethod(request.getPaymentMethod());
            payment.setAmount(ticket.getPrice());
            payment.setStatus(PaymentStatus.PENDING);
            paymentRepository.save(payment);
        }

        return toDTO(ticket);
    }


    @Override
    @Transactional
    public TicketResponseDTO cancelTicket(Integer ticketId, CancelTicketRequest request) {
        Account currentUser = getCurrentUser();
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy vé"));

        if (ticket.getStatus() != TicketStatus.PAID) {
            throw new IllegalStateException("Chỉ vé đang BOOKED mới được hủy");
        }

        // Quyền: Admin có thể hủy mọi vé, User chỉ hủy vé của mình
        boolean isAdmin = currentUser.getAccountRoles().stream()
                .anyMatch(ar -> ar.getRole().getRoleName() == RoleName.ROLE_ADMIN);

        if (!isAdmin && !ticket.getAccount().getId().equals(currentUser.getId())) {
            throw new SecurityException("Bạn không có quyền hủy vé của người khác");
        }

        // Check policy tồn tại cho tuyến
        Route route = ticket.getSchedule().getRoute();
        CancellationPolicy policy = cancellationPolicyRepository.findByRoute_Id(route.getId())
                .orElseThrow(() -> new IllegalStateException("Không tìm thấy chính sách hủy cho tuyến này"));

        // Check đã có lịch sử hủy chưa
        if (ticketCancellationRepository.findByTicket_Id(ticketId).isPresent()) {
            throw new IllegalStateException("Vé này đã được hủy trước đó");
        }

        // Check giới hạn thời gian hủy (giả định cancellationTimeLimit là **phút**)
        LocalDateTime now = LocalDateTime.now();
        if (ticket.getDepartureTime() != null) {
            long minutesBeforeDeparture = Duration.between(now, ticket.getDepartureTime()).toMinutes();
            if (minutesBeforeDeparture < policy.getCancelTimeLimitMinutes()) {
                throw new IllegalStateException("Đã quá thời hạn cho phép hủy vé theo chính sách");
            }
        }

        // Cập nhật trạng thái vé
        ticket.setStatus(TicketStatus.CANCELLED);
        ticketRepository.save(ticket);

        // Tính tiền hoàn
        double refund = Math.round(ticket.getPrice() * policy.getRefundPercentage() / 100.0 * 100.0) / 100.0;

        // Lưu lịch sử hủy
        TicketCancellation cancellation = new TicketCancellation();
        cancellation.setTicket(ticket);
        cancellation.setCanceledBy(currentUser);
        cancellation.setReason(request.getReason());
        cancellation.setRefundAmount(refund);
        ticketCancellationRepository.save(cancellation);

        return toDTO(ticket);
    }

    private TicketResponseDTO toDTO(Ticket t) {
        return TicketResponseDTO.builder()
                .ticketId(t.getId())
                .status(t.getStatus().name())
                .price(t.getPrice())
                .routeId(t.getSchedule().getRoute().getId())
                .departureStation(t.getSchedule().getRoute().getDepartureStation().getName())
                .arrivalStation(t.getSchedule().getRoute().getArrivalStation().getName())
                .busId(t.getSeat().getBus().getId())
                .busName(t.getSeat().getBus().getName())
                .licensePlate(t.getSeat().getBus().getLicensePlate())
                .seatId(t.getSeat().getId())
                .seatNumberName(t.getSeat().getSeatNumberName())
                .seatType(t.getSeat().getSeatType().name())
                .accountId(t.getAccount().getId())
                .customerName(t.getAccount().getLastName() + " " + t.getAccount().getFirstName())
                .build();
    }

    private Account getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal().equals("anonymousUser")) {
            throw new SecurityException("Bạn chưa đăng nhập");
        }
        AccountPrincipal principal = (AccountPrincipal) authentication.getPrincipal();
        return principal.getAccount();
    }
}
