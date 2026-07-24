package com.ledangkhoa.HrSystem.modules.employee.entity;

import com.ledangkhoa.HrSystem.common.constant.EmployeeStatus;
import com.ledangkhoa.HrSystem.common.constant.Role;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.jdbc.core.RowMapper;

import java.sql.Timestamp;
import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder

public class Employee {
    String id;
    String username;
    String password;
    String fullName;
    String email;
    String phone;
    String department;
    Role role;
    EmployeeStatus employeeStatus;
    Instant createAt;

    public Employee(Employee employee) {
        this.id = employee.id;
        this.username = employee.username;
        this.password = employee.password;
        this.fullName = employee.fullName;
        this.email = employee.email;
        this.phone = employee.phone;
        this.department = employee.department;
        this.role = employee.role;
        this.employeeStatus = employee.employeeStatus;
        this.createAt = employee.createAt;
    }

    public static final RowMapper<Employee> ROW_MAPPER = (rs, rowNum) -> {
        Employee employee = new Employee();

        employee.setId(rs.getString("id"));
        employee.setUsername(rs.getString("username"));
        employee.setPassword(rs.getString("password"));
        employee.setFullName(rs.getString("full_name"));
        employee.setEmail(rs.getString("email"));
        employee.setPhone(rs.getString("phone"));
        employee.setDepartment(rs.getString("department"));
        employee.setRole(Role.valueOf(rs.getString("role")));
        employee.setEmployeeStatus(EmployeeStatus.valueOf(rs.getString("employeeStatus")));

        Timestamp ts = rs.getTimestamp("create_at");
        if (ts != null) {
            employee.setCreateAt(ts.toInstant());
        }

        return employee;
    };
}
