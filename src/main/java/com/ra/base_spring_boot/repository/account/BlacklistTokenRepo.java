package com.ra.base_spring_boot.repository.account;


import com.ra.base_spring_boot.model.entity.auth.BlacklistToken;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BlacklistTokenRepo extends JpaRepository<BlacklistToken, Integer> {
    boolean existsByToken(String token);
}
