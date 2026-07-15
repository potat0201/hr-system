package com.ledangkhoa.HrSystem.modules.employee.dto.response;

import com.ledangkhoa.HrSystem.common.constant.EmployeeStatus;
import com.ledangkhoa.HrSystem.common.constant.Role;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder

public class EmployeeResponse {
    String id;
    String username;
    String fullName;
    String email;
    String phone;
    String department;
    Role role;
    EmployeeStatus employeeStatus;
    LocalDateTime createAt;
}
