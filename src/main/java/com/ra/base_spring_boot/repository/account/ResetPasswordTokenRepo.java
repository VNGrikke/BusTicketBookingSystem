package com.ra.base_spring_boot.repository.account;


import com.ra.base_spring_boot.model.entity.Account;
import com.ra.base_spring_boot.model.entity.auth.ResetPasswordToken;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ResetPasswordTokenRepo extends JpaRepository<ResetPasswordToken, Integer> {
    Optional<ResetPasswordToken> findByToken(String token);
    Optional<ResetPasswordToken> findByAccount_Id(Integer accountId);
    boolean existsByAccount_Id(Integer accountId);
    void deleteByAccount_Id(Integer accountId);
    @Lock(LockModeType.PESSIMISTIC_WRITE) // tránh double-click
    @Query("select t from ResetPasswordToken t where t.account.id = :accountId")
    Optional<ResetPasswordToken> findAndLockByAccountId(@Param("accountId") Integer accountId);

}

