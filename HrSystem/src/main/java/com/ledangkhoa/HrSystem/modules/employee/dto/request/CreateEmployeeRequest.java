package com.ledangkhoa.HrSystem.modules.employee.dto.request;

import com.ledangkhoa.HrSystem.common.constant.Role;
import lombok.*;
import lombok.experimental.FieldDefaults;

import javax.validation.constraints.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder

public class CreateEmployeeRequest {
    String id;

    @NotBlank(message = "Username must not be blank")
    @Size(min = 4, max = 50, message = "Username must be between 4 and 50 characters")
    String username;

    @NotBlank(message = "Password must not be blank")
    @Size(min = 8, max = 100, message = "Password must be at least 8 characters")
    @Pattern(
            regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$",
            message = "Password must contain at least one letter and one number"
    )
    String password;

    @NotBlank(message = "Full name must not be blank")
    @Size(max = 50, message = "Full name must not exceed 50 characters")
    String fullName;

    @NotBlank(message = "Email must not be blank")
    @Email(message = "Email format is invalid")
    @Size(max = 150, message = "Email must not exceed 150 characters")
    String email;

    @NotBlank(message = "Phone number must not be blank")
    @Pattern(
            regexp = "^[0-9]{9,15}$",
            message = "Phone number must contain 9 to 15 digits"
    )
    String phone;

    @NotBlank(message = "Department must not be blank")
    @Size(max = 100, message = "Department must not exceed 100 characters")
    String department;

    @NotNull(message = "Role must not be null")
    Role role;
}
