package com.ra.base_spring_boot.service.impl;

import com.ra.base_spring_boot.dto.req.LoginRequest;
import com.ra.base_spring_boot.dto.req.RegisterRequest;
import com.ra.base_spring_boot.dto.resp.ApiResponse;
import com.ra.base_spring_boot.dto.resp.DisplayAccountDTO;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.exception.HttpForbiden;
import com.ra.base_spring_boot.model.auth.BlacklistToken;
import com.ra.base_spring_boot.model.auth.ResetPasswordToken;
import com.ra.base_spring_boot.model.entity.Account;
import com.ra.base_spring_boot.model.entity.Role;
import com.ra.base_spring_boot.model.entity.ids.AccountRoleId;
import com.ra.base_spring_boot.model.entity.weeks.AccountRole;
import com.ra.base_spring_boot.model.enums.AccountStatus;
import com.ra.base_spring_boot.model.enums.RoleName;
import com.ra.base_spring_boot.repository.*;
import com.ra.base_spring_boot.repository.account.RoleRepo;
import com.ra.base_spring_boot.security.jwt.JwtTokenProvider;
import com.ra.base_spring_boot.security.principle.AccountPrincipal;
import com.ra.base_spring_boot.service.AuthService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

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

    @Override
    public ApiResponse<DisplayAccountDTO> register(RegisterRequest request) {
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
        account.setStatus(AccountStatus.ACTIVE);

        account = accountRepo.save(account);

        Role role = roleRepo.findByRoleName(RoleName.ROLE_USER)
                .orElseThrow(() -> new NoSuchElementException("Default role does not exist"));

        AccountRole accountRole = new AccountRole();
        accountRole.setId(new AccountRoleId(account.getId(), role.getId()));
        accountRole.setAccount(account);
        accountRole.setRole(role);
        accountRoleRepo.save(accountRole);

        List<RoleName> roles = accountRoleRepo.findRoleNamesByAccountId(account.getId());

        DisplayAccountDTO dto = new DisplayAccountDTO(
                account.getId(),
                account.getFirstName() + " " + account.getLastName(),
                account.getEmail(),
                account.getPhone(),
                account.getStatus(),
                roles.stream().map(Enum::name).toList()
        );

        return ApiResponse.success(dto, "Đăng ký thành công");
    }


    @Override
    public ApiResponse<Map<String, String>> login(LoginRequest req) {
        Account acc = accountRepo.findByEmail(req.getEmail())
                .orElseThrow(() -> new HttpBadRequest("Email or password is incorrect"));

        if (!passwordEncoder.matches(req.getPassword(), acc.getPassword())) {
            throw new HttpBadRequest("Email or password is incorrect");
        }

        if (acc.getStatus() != AccountStatus.ACTIVE) {
            throw new HttpForbiden("Account is locked or not activated");
        }



        AccountPrincipal principal = new AccountPrincipal(acc);
        String token = jwtTokenProvider.generateToken(principal);

        Map<String, String> data = Map.of("accessToken", token);

        return ApiResponse.success(data, "Login successful");
    }

    @Override
    public ApiResponse<String> logout(String token) {
        if (!StringUtils.hasText(token)) {
            throw new HttpBadRequest("Token không hợp lệ!");
        }

        Date expiry = jwtTokenProvider.getExpiryDateFromToken(token);

        BlacklistToken blacklist = new BlacklistToken();
        blacklist.setToken(token);
        blacklist.setExpiryDate(expiry.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());

        blacklistTokenRepo.save(blacklist);

        return ApiResponse.success("Đăng xuất thành công", "Token đã bị vô hiệu hóa");
    }

    @Override
    public ApiResponse<Object> sendResetPasswordToken(String email) {
        Account account = accountRepo.findByEmail(email)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy tài khoản với email: " + email));

        String token = UUID.randomUUID().toString();
        ResetPasswordToken resetToken = new ResetPasswordToken(token, account, LocalDateTime.now().plusMinutes(15));
        resetPasswordTokenRepo.save(resetToken);
        String appBaseUrl = "http://localhost:8080";

        String resetLink = appBaseUrl + "/reset-password?token=" + token;
        String content = "Nhấn vào link sau để đặt lại mật khẩu: " + resetLink;

        emailService.sendMail(account.getEmail(), "Đặt lại mật khẩu", content);

        return ApiResponse.success(null, "Email đặt lại mật khẩu đã được gửi!");
    }

    @Override
    public ApiResponse<Object> resetPassword(String token, String newPassword) {
        ResetPasswordToken resetToken = resetPasswordTokenRepo.findByToken(token)
                .orElseThrow(() -> new HttpBadRequest("Token không hợp lệ!"));

        if (resetToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new HttpBadRequest("Token đã hết hạn!");
        }

        Account account = resetToken.getAccount();
        account.setPassword(passwordEncoder.encode(newPassword));
        accountRepo.save(account);

        resetPasswordTokenRepo.delete(resetToken);

        return ApiResponse.success(null, "Đặt lại mật khẩu thành công!");
    }

}
