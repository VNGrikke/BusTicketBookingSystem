package com.ra.base_spring_boot.dto.resp.account;


import com.ra.base_spring_boot.model.enums.AccountStatus;
import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DisplayAccountDTO {
    private Integer id;
    private String fullName;
    private String email;
    private String phone;
    private AccountStatus status;
    private List<String> roles;
}