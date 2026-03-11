package com.ra.base_spring_boot.repository.account;


import com.ra.base_spring_boot.model.entity.ids.AccountRoleId;
import com.ra.base_spring_boot.model.entity.weeks.AccountRole;
import com.ra.base_spring_boot.model.enums.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AccountRoleRepo extends JpaRepository<AccountRole, AccountRoleId> {
    @Query("""
       select r.roleName from AccountRole ar
       join ar.role r
       where ar.account.id = :accountId
       """)
    List<RoleName> findRoleNamesByAccountId(@Param("accountId") Integer accountId);

}