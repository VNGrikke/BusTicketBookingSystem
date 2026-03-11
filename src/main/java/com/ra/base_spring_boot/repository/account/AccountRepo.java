package com.ra.base_spring_boot.repository.account;


import com.ra.base_spring_boot.model.entity.Account;
import com.ra.base_spring_boot.model.enums.AccountStatus;
import com.ra.base_spring_boot.model.enums.RoleName;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AccountRepo extends JpaRepository<Account,Integer> {
    Optional<Account> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByPhone(String phone);

    @Query("""
        SELECT a FROM Account a
        WHERE LOWER(a.firstName) LIKE LOWER(CONCAT('%', :kw, '%'))
           OR LOWER(a.lastName)  LIKE LOWER(CONCAT('%', :kw, '%'))
    """)
    Page<Account> search(@Param("kw") String keyword, Pageable pageable);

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

    List<Account> findByStatusAndCreatedAtBefore(AccountStatus status, LocalDateTime time);
}
