package com.ra.base_spring_boot.dto.request.account;

import com.ra.base_spring_boot.model.enums.RoleName;
import com.ra.base_spring_boot.validate.ValidEmail;
import com.ra.base_spring_boot.validate.ValidPassword;
import com.ra.base_spring_boot.validate.ValidPhone;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class CreateAccountRequest {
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

    @Size(min = 1, message = "Please select at least one role")
    private List<String> role;

}
