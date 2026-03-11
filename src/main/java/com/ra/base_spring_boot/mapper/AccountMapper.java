package com.ra.base_spring_boot.mapper;

import com.ra.base_spring_boot.dto.resp.account.DisplayAccountDTO;
import com.ra.base_spring_boot.model.entity.Account;
import com.ra.base_spring_boot.security.principle.AccountPrincipal;
import org.springframework.security.core.GrantedAuthority;

public class AccountMapper {

    private static  DisplayAccountDTO toDisplayDTO(Account acc) {
        AccountPrincipal principal = new AccountPrincipal(acc);
        return new DisplayAccountDTO(
                acc.getId(),
                principal.getFullName(),
                acc.getEmail(),
                acc.getPhone(),
                acc.getStatus(),
                principal.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .toList()
        );
    }
}
