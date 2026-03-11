package com.ra.base_spring_boot.dto.request.auth;


import com.ra.base_spring_boot.validate.ValidEmail;
import com.ra.base_spring_boot.validate.ValidPassword;
import com.ra.base_spring_boot.validate.ValidPhone;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class RegisterRequest {
    @NotBlank(message = "First name must not be blank")
    private String firstName;

    @NotBlank(message = "Last name must not be blank")
    private String lastName;

    @ValidEmail(message = "Invalid email format")
    @NotBlank(message = "Email must not be blank")
    private String email;

    @NotBlank(message = "Password must not be blank")
    @ValidPassword(message = "Password must be at least 8 characters long and include at least 1 letter and 1 number")
    private String password;

    @NotBlank(message = "Phone number must not be blank")
    @ValidPhone(message = "Invalid Vietnamese phone number format")
    private String phone;
}

