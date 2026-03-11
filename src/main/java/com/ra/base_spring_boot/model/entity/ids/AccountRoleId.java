package com.ra.base_spring_boot.model.entity.ids;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;

@Embeddable
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@EqualsAndHashCode
public class AccountRoleId implements Serializable {
    @Column(name = "account_id", nullable = false)
    private Integer accountId;

    @Column(name = "role_id", nullable = false)
    private Integer roleId;
}
