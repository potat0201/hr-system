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

public class UpdateEmployeeRequest {
    @Size(min = 4, max = 50, message = "Username must be between 4 and 50 characters")
    String username;

    @Size(max = 50, message = "Full name must not exceed 50 characters")
    String fullName;

    @Email(message = "Email format is invalid")
    @Size(max = 150, message = "Email must not exceed 150 characters")
    String email;

    @Pattern(
            regexp = "^[0-9]{9,15}$",
            message = "Phone number must contain 9 to 15 digits"
    )
    String phone;

    @Size(max = 100, message = "Department must not exceed 100 characters")
    String department;

    Role role;
}
