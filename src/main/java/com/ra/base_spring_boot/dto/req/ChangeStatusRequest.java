package com.ra.base_spring_boot.dto.req;


import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ChangeStatusRequest {

    @NotNull(message = "Vui lòng chọn trạng thái!")
    private String status;
}
