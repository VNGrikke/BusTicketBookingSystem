package com.ra.base_spring_boot.dto.request.schedule;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class EmailTarget {
    private String email;
    private String fullName;
}
