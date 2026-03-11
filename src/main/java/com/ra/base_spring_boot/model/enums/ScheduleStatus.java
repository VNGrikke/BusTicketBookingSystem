package com.ra.base_spring_boot.model.enums;

public enum ScheduleStatus {
    OPEN, // lịch trình mở, còn có thể đặt vé
    CLOSED, // không cho đặt vé nữa: hết ghế, admin đóng, hết thời gian
    CANCELLED // chuyến bị hủy -> cần có quy trình hoàn tiền cho tất cả vé paid
}

