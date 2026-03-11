package com.ra.base_spring_boot.security.principle;


import com.ra.base_spring_boot.model.entity.Account;
import com.ra.base_spring_boot.model.entity.Role;
import com.ra.base_spring_boot.model.entity.weeks.AccountRole;
import com.ra.base_spring_boot.model.enums.AccountStatus;
import com.ra.base_spring_boot.model.enums.RoleName;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

@Getter
@RequiredArgsConstructor
public class AccountPrincipal implements UserDetails {

    private final Account account;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // account.getAccountRoles() -> AccountRole -> Role -> RoleName
        return account.getAccountRoles().stream()
                .map(AccountRole::getRole)
                .map(Role::getRoleName)
                .map(roleName -> new SimpleGrantedAuthority(roleName.name()))
                .toList();
    }

    @Override
    public String getPassword() {
        return account.getPassword();
    }

    @Override
    public String getUsername() {
        return account.getEmail();
    }


    @Override
    public boolean isAccountNonLocked() {
        return account.getStatus() == AccountStatus.ACTIVE;
    }

    public boolean hasRole(RoleName role) {
        return getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals(role.name()));
    }



    @Override
    public boolean isEnabled() {
        return account.getStatus() == AccountStatus.ACTIVE;
    }

    public Integer getId() { return account.getId(); }
    public String getFullName() { return account.getFirstName() + " " + account.getLastName(); }
    public String getEmail() { return account.getEmail(); }
    public String getPhone() { return account.getPhone(); }
//    public Integer getCompanyId() {
//        if (account.getAccountBusCompany() != null && account.getAccountBusCompany().getBusCompany() != null) {
//            return account.getAccountBusCompany().getBusCompany().getId();
//        }
//        return null;
//    }
}
