package com.ra.base_spring_boot.dto.request.ticket.cancel;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class CancelByScheduleRequest {
    @NotNull(message = "Schedule ID must not be null")
    private Integer scheduleId;

    private Integer accountId; // null = chính chủ; admin/mod có thể chỉ định user

    @NotBlank(message = "Reason must not be blank")
    private String reason;
}