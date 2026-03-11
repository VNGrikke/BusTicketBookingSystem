package com.ra.base_spring_boot.services.auth;

import com.ra.base_spring_boot.model.entity.Account;

public interface AccountActivationService {
    void createActivationToken(Account account);
    void activateAccount(String email, String otp);
    void resendActivationToken(String email);
}
