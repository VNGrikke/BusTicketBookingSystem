package com.ra.base_spring_boot.model.entity.weeks;

import com.ra.base_spring_boot.model.entity.Account;
import com.ra.base_spring_boot.model.entity.Role;

import com.ra.base_spring_boot.model.entity.ids.AccountRoleId;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
        name = "account_role"
)
@Getter
@Setter
@NoArgsConstructor
public class AccountRole {

    @EmbeddedId
    private AccountRoleId id;

    @ManyToOne(optional = false)
    @MapsId("accountId")
    @JoinColumn(
            name = "account_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_accountrole_user")
    )
    private Account account;

    @ManyToOne(optional = false)
    @MapsId("roleId")
    @JoinColumn(
            name = "role_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_accountrole_role")
    )

    private Role role;
}


