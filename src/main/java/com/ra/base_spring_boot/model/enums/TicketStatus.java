package com.ra.base_spring_boot.model.enums;

public enum TicketStatus {
    PENDING, // đặt tạm kiểu giữ ghế và có thời hạn, hết hạn tự động làm mới lại
    PAID, // nếu user trả tiền rồi
    CANCELLED, // nếu user hủy và chưa hoàn tiền
    EXPIRED, // nếu hết hạn giữ ghế
    REFUNDED // trạng thái sau của cancelled nếu đã hoàn tiền thành công.
    ,COMPLETED // hoàn thành chuyến đi
}
