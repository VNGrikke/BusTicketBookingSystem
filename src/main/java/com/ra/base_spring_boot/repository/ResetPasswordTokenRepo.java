package com.ra.base_spring_boot.repository;

import com.ra.base_spring_boot.model.auth.ResetPasswordToken;
import com.ra.base_spring_boot.model.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ResetPasswordTokenRepo extends JpaRepository<ResetPasswordToken, Integer> {
    Optional<ResetPasswordToken> findByToken(String token);
    void deleteByAccount(Account account);
}

