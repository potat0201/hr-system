package com.ledangkhoa.HrSystem.modules.employee.repository;

import com.ledangkhoa.HrSystem.common.repository.BaseRepository;
import com.ledangkhoa.HrSystem.modules.employee.dto.request.UpdateEmployeeRequest;
import com.ledangkhoa.HrSystem.modules.employee.entity.Employee;
import org.slf4j.Logger;
import org.springframework.jdbc.core.namedparam.BeanPropertySqlParameterSource;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;

@Repository
public class EmployeeDao extends BaseRepository<Employee> {
    private final Logger logger;

    public EmployeeDao(NamedParameterJdbcTemplate jdbcTemplate, Logger logger) {
        super(jdbcTemplate, Employee.ROW_MAPPER, "employee", "id");
        this.logger = logger;
    }

    public Employee save(Employee employee) {

        // Thêm đoạn ON DUPLICATE KEY UPDATE vào cuối câu lệnh INSERT
        String sql = "INSERT INTO employee " +
                "(id, username, password, full_name, email, phone, department, role, employeeStatus, create_at) " +
                "VALUES (:id, :username, :password, :fullName, :email, :phone, :department, :role, :employeeStatus, :createAt) " +
                "ON DUPLICATE KEY UPDATE " +
                "username = :username, " +
                "password = :password, " +
                "full_name = :fullName, " +
                "email = :email, " +
                "phone = :phone, " +
                "department = :department, " +
                "role = :role, " +
                "employeeStatus = :employeeStatus, " +
                "create_at = :createAt";

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", employee.getId())
                .addValue("username", employee.getUsername())
                .addValue("password", employee.getPassword())
                .addValue("fullName", employee.getFullName())
                .addValue("email", employee.getEmail())
                .addValue("phone", employee.getPhone())
                .addValue("department", employee.getDepartment())
                .addValue("role", employee.getRole().name())
                .addValue("employeeStatus", employee.getEmployeeStatus().name())
                .addValue("createAt", Timestamp.from(employee.getCreateAt()));

        jdbcTemplate.update(sql, params);

        return employee;
    }
    public boolean existsByEmail(String email) {
        String sql = "SELECT EXISTS (" +
                "SELECT 1 " +
                "FROM employee " +
                "where email = :email" +
                ") AS is_exists";

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("email", email);

        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(sql, params, Boolean.class));
    }

    public boolean existsByPhone(String phone) {
        String sql = "SELECT EXISTS (" +
                "SELECT 1 " +
                "FROM employee " +
                "where phone = :phone " +
                ") AS is_exists";

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("phone", phone);

        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(sql, params, Boolean.class));
    }

    public boolean existsByUsername(String username) {
        String sql = "SELECT EXISTS (" +
                "SELECT 1 " +
                "FROM employee " +
                "where username = :username " +
                ") AS is_exists";

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("username", username);

        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(sql, params, Boolean.class));
    }

    public List<Employee> findAllAndSort(String columnName) {
        String sql = "SELECT * FROM employee " +
                "ORDER BY :columnName ASC";

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("columnName", columnName);

        return jdbcTemplate.query(sql, params, Employee.ROW_MAPPER);
    }

    public Employee findByFullName(String fullName) {
        String sql = "SELECT * FROM employee " +
                "WHERE full_name LIKE :fullName";

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("fullName", fullName + "%");

        return jdbcTemplate.queryForObject(sql, params, Employee.ROW_MAPPER);
    }

    public Employee findByUsername(String username) {
        String sql = "SELECT * FROM employee " +
                "WHERE username = :username";

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("username", username);

        return jdbcTemplate.queryForObject(sql, params, Employee.ROW_MAPPER);
    }

    public boolean existsById(String id) {
        return true;
    }

    public void deleteAll() {
        String sql = "DELETE FROM employee";
        MapSqlParameterSource params = new MapSqlParameterSource();

        jdbcTemplate.update(sql, params);
    }
}
