package com.ra.base_spring_boot.dto.response.ticket.pay;

import com.ra.base_spring_boot.model.enums.PaymentMethod;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
public class CreatePaymentByScheduleResponse {
    private PaymentMethod method;           // ONLINE/CASH
    private PaymentSummaryDTO payment;      // luôn có
    private ReservationDTO reservation;     // thông tin giữ chỗ đã dùng để tính tiền

    // Nhánh ONLINE: đã commit => có vé + hóa đơn
    private List<TicketDTO> tickets;        // chỉ set khi ONLINE
    private InvoiceDTO invoice;             // chỉ set khi ONLINE

    // Nhánh CASH: note hướng dẫn
    private CashNoteDTO cash;               // chỉ set khi CASH
}