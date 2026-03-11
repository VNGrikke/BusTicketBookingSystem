package com.ra.base_spring_boot.dto.response.account;


import com.ra.base_spring_boot.model.enums.AccountStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AccountResponseDTO {
    private Integer id;
    private String fullName;
    private String email;
    private String phone;
    private AccountStatus status;
    private List<String> roles;
}