package com.ra.base_spring_boot.model.enums;

public enum PaymentStatus { PENDING,
    COMPLETED, // sau đó thì chuyển ticket = paid
    FAILED, // tikcet giữ nguyên pending cho đến khi thành công hoặc expired
    REFUNDED
}
