package com.ra.base_spring_boot.services.impl.auth;


import com.ra.base_spring_boot.dto.request.auth.LoginRequest;
import com.ra.base_spring_boot.dto.request.auth.RegisterRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.account.AccountResponseDTO;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.exception.HttpForbiden;
import com.ra.base_spring_boot.model.entity.Account;
import com.ra.base_spring_boot.model.entity.Role;
import com.ra.base_spring_boot.model.entity.auth.BlacklistToken;
import com.ra.base_spring_boot.model.entity.auth.ResetPasswordToken;
import com.ra.base_spring_boot.model.entity.ids.AccountRoleId;
import com.ra.base_spring_boot.model.entity.weeks.AccountRole;
import com.ra.base_spring_boot.model.enums.AccountStatus;
import com.ra.base_spring_boot.model.enums.RoleName;
import com.ra.base_spring_boot.repository.account.*;
import com.ra.base_spring_boot.security.jwt.JwtTokenProvider;
import com.ra.base_spring_boot.security.principle.AccountPrincipal;
import com.ra.base_spring_boot.services.auth.AccountActivationService;
import com.ra.base_spring_boot.services.auth.AuthService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AccountRepo accountRepo;
    private final RoleRepo roleRepo;
    private final AccountRoleRepo accountRoleRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final BlacklistTokenRepo blacklistTokenRepo;
    private final ResetPasswordTokenRepo resetPasswordTokenRepo;
    private final EmailService emailService;
    private final ActivationTokenRepo activationTokenRepo;
    private final AccountActivationService accountActivationService;

    @Override
    public ApiResponse<AccountResponseDTO> register(RegisterRequest request) {
        if (accountRepo.existsByEmail(request.getEmail())) {
            throw new HttpBadRequest("Email already exists");
        }
        if (accountRepo.existsByPhone(request.getPhone())) {
            throw new HttpBadRequest("Phone number already exists");
        }

        Account account = new Account();
        account.setFirstName(request.getFirstName());
        account.setLastName(request.getLastName());
        account.setEmail(request.getEmail());
        account.setPhone(request.getPhone());
        account.setPassword(passwordEncoder.encode(request.getPassword()));
        account.setStatus(AccountStatus.NOT_ACTIVATED);

        account = accountRepo.save(account);

        Role role = roleRepo.findByRoleName(RoleName.ROLE_USER)
                .orElseThrow(() -> new NoSuchElementException("Default role does not exist"));

        AccountRole accountRole = new AccountRole();
        accountRole.setId(new AccountRoleId(account.getId(), role.getId()));
        accountRole.setAccount(account);
        accountRole.setRole(role);
        accountRoleRepo.save(accountRole);

        List<RoleName> roles = accountRoleRepo.findRoleNamesByAccountId(account.getId());

        // Gửi OTP kích hoạt
        accountActivationService.createActivationToken(account);

        AccountResponseDTO dto = new AccountResponseDTO(
                account.getId(),
                account.getFirstName() + " " + account.getLastName(),
                account.getEmail(),
                account.getPhone(),
                account.getStatus(),
                roles.stream().map(Enum::name).toList()
        );

        return ApiResponse.success(dto, "Register successfully!");
    }


    @Override
    public ApiResponse<Map<String, String>> login(LoginRequest req) {
        Account acc = accountRepo.findByEmail(req.getEmail())
                .orElseThrow(() -> new HttpBadRequest("Email or password is incorrect"));

        if (!passwordEncoder.matches(req.getPassword(), acc.getPassword())) {
            throw new HttpBadRequest("Email or password is incorrect");
        }

        if (acc.getStatus() == AccountStatus.BLOCKED) {
            throw new HttpForbiden("Account is locked");
        }



        AccountPrincipal principal = new AccountPrincipal(acc);
        String token = jwtTokenProvider.generateToken(principal);

        Map<String, String> data = Map.of("accessToken", token);

        return ApiResponse.success(data, "Login successful");
    }

    @Override
    public ApiResponse<String> logout(String token) {
        if (!StringUtils.hasText(token)) {
            throw new HttpBadRequest("Invalid token!");
        }

        Date expiry = jwtTokenProvider.getExpiryDateFromToken(token);

        BlacklistToken blacklist = new BlacklistToken();
        blacklist.setToken(token);
        blacklist.setExpiryDate(expiry.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());

        blacklistTokenRepo.save(blacklist);

        return ApiResponse.success("Logout successful", "The token has been invalidated");
    }


    @Override
    @Transactional
    public ApiResponse<Object> sendResetPasswordToken(String email) {
        Account account = accountRepo.findByEmail(email)
                .orElseThrow(() -> new NoSuchElementException("No account found with email: " + email));

        final int TOKEN_EXP_MIN = 15;  // token sống 15'
        final int THROTTLE_MIN = 20;   // 20' mới cho gửi lại

        LocalDateTime now = LocalDateTime.now();

        // khóa hàng nếu có token hiện có để chống spam song song
        Optional<ResetPasswordToken> optExisting = resetPasswordTokenRepo.findAndLockByAccountId(account.getId());

        if (optExisting.isPresent()) {
            ResetPasswordToken existing = optExisting.get();

            // lần gửi gần nhất = expiryDate - TOKEN_EXP_MIN
            LocalDateTime lastSentAt = existing.getExpiryDate().minusMinutes(TOKEN_EXP_MIN);
            LocalDateTime allowAfter = lastSentAt.plusMinutes(THROTTLE_MIN);

            if (now.isBefore(allowAfter)) {
                long secondsLeft = Duration.between(now, allowAfter).getSeconds();
                long minLeft = secondsLeft / 60;
                long secLeft = secondsLeft % 60;
                throw new HttpBadRequest(
                        String.format("You have just requested recently. Try again in %d minutes %d seconds.", minLeft, secLeft)
                );
            }

            // qua cửa 20': XÓA token cũ rồi tạo mới
            resetPasswordTokenRepo.deleteByAccount_Id(account.getId());
        }

        String token = UUID.randomUUID().toString();
        ResetPasswordToken resetToken = new ResetPasswordToken(token, account, now.plusMinutes(TOKEN_EXP_MIN));
        resetPasswordTokenRepo.save(resetToken);

        String appBaseUrl = "http://localhost:8080";
        String resetLink = appBaseUrl + "/reset-password?token=" + token;
        String content = "Click the following link to reset your password: " + resetLink;

        emailService.sendMail(account.getEmail(), "Password Reset", content);

        return ApiResponse.success(null, "Password reset email has been sent!");
    }


    @Override
    public ApiResponse<Object> resetPassword(String token, String newPassword) {
        String PASSWORD_REGEX = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{8,}$";

        if (newPassword == null || !newPassword.matches(PASSWORD_REGEX)) {
            throw new HttpBadRequest("Mật khẩu phải tối thiểu 8 ký tự, gồm cả chữ và số.");
        }

        ResetPasswordToken resetToken = resetPasswordTokenRepo.findByToken(token)
                .orElseThrow(() -> new HttpBadRequest("Invalid token!"));

        if (resetToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new HttpBadRequest("Token has expired!");
        }


        Account account = resetToken.getAccount();

        if (passwordEncoder.matches(newPassword, account.getPassword())) {
            throw new HttpBadRequest("The new password cannot be the same as the old password.");
        }

        account.setPassword(passwordEncoder.encode(newPassword));
        accountRepo.save(account);

        resetPasswordTokenRepo.delete(resetToken);

        return ApiResponse.success(null, "Password has been reset successfully!");
    }

    @Override
    public ApiResponse<Object> activateAccount(String email, String otp) {
        accountActivationService.activateAccount(email, otp);
        return ApiResponse.success(null, "Account activated successfully!");
    }


}
