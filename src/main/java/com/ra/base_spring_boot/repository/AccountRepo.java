package com.ra.base_spring_boot.repository;

import com.ra.base_spring_boot.model.entity.Account;

import com.ra.base_spring_boot.model.enums.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AccountRepo extends JpaRepository<Account,Integer> {
    Optional<Account> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByPhone(String phone);

    @Query("""
           select distinct a from Account a
           left join fetch a.accountRoles ar
           left join fetch ar.role
           where a.id = :id
           """)
    Optional<Account> findByIdWithRoles(@Param("id") Integer id);

    @Query("""
   select distinct a from Account a
   left join fetch a.accountRoles ar
   left join fetch ar.role
   where a.email = :email
""")
    Optional<Account> findByEmailWithRoles(@Param("email") String email);

    Optional<Account> findAccountByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Integer id);
    boolean existsByPhoneAndIdNot(String phone, Integer id);
    @Query("SELECT a FROM Account a JOIN a.accountRoles ar WHERE ar.role.roleName = :roleName")
    List<Account> findByRoleName(@Param("roleName") RoleName roleName);

}
