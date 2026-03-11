package com.ra.base_spring_boot.repository.account;


import com.ra.base_spring_boot.model.entity.Role;
import com.ra.base_spring_boot.model.enums.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepo extends JpaRepository<Role, Integer> {
    Optional<Role> findByRoleName(RoleName roleName);
}
