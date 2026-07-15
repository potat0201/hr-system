package com.ledangkhoa.HrSystem.modules.employee.service;

import com.ledangkhoa.HrSystem.common.constant.AuditAction;
import com.ledangkhoa.HrSystem.common.constant.EmployeeStatus;
import com.ledangkhoa.HrSystem.common.constant.TargetType;
import com.ledangkhoa.HrSystem.common.exception.AppException;
import com.ledangkhoa.HrSystem.common.exception.ErrorCode;
import com.ledangkhoa.HrSystem.modules.employee.dto.request.CreateEmployeeRequest;
import com.ledangkhoa.HrSystem.modules.employee.dto.request.UpdateEmployeeRequest;
import com.ledangkhoa.HrSystem.modules.employee.dto.response.EmployeeInfo;
import com.ledangkhoa.HrSystem.modules.employee.dto.response.EmployeeResponse;
import com.ledangkhoa.HrSystem.modules.employee.entity.Employee;
import com.ledangkhoa.HrSystem.modules.employee.repository.EmployeeDao;
import com.ledangkhoa.HrSystem.modules.log.service.LogForAudit;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.slf4j.Logger;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor

public class EmployeeService {
    PasswordEncoder passwordEncoder;
    EmployeeDao employeeDao;
    RedisTemplate<String, EmployeeInfo> redisEmployeeInfo;
    RedisTemplate<String, String> redisEmployeePage;
    LogForAudit logForAudit;
    Logger logger;

    @PreAuthorize("hasRole('ADMIN')")
    public EmployeeResponse createEmployee(CreateEmployeeRequest request) {
        StringBuilder msg = new StringBuilder();
        msg.append("|EmployeeService|createEmployee|request=").append(request.toString());

        logger.info(msg.toString());

        if (employeeDao.existsByUsername(request.getUsername())) {
            throw new AppException(ErrorCode.USERNAME_EXISTED);
        }

        if (employeeDao.existsByEmail(request.getEmail())) {
            throw new AppException(ErrorCode.EMAIL_EXISTED);
        }

        if (employeeDao.existsByPhone(request.getPhone())) {
            throw new AppException(ErrorCode.PHONE_EXISTED);
        }

        Employee employee = Employee.builder()
                .id(request.getId() == null ? UUID.randomUUID().toString() : request.getId())
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .department(request.getDepartment())
                .role(request.getRole())
                .employeeStatus(EmployeeStatus.ACTIVE)
                .createAt(Instant.now())
                .build();

        // Luu user vao DB
        employeeDao.save(employee);
        logger.info(msg.append("|saveDB=successful").toString());

        // Luu thong tin user vao redis
        redisEmployeeInfo.opsForValue().set("employee:" + employee.getId(), toEmployeeInfo(employee));
        logger.info(msg.append("|saveRedis=successful").toString());

        // Tao log va push vao queue
        logForAudit.forEmployeeActionLog(AuditAction.CREATE_EMPLOYEE, TargetType.EMPLOYEE, null, employee);
        logger.info(msg.append("|pushLog=successful").toString());

        return toEmployeeResponse(employee);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public EmployeeResponse updateEmployee(String employeeId, UpdateEmployeeRequest request) {
        StringBuilder msg = new StringBuilder();
        msg.append("|EmployeeService|updateEmployee|employee=").append(employeeId).append("|request=").append(request);

        logger.info(msg.toString());

        Employee employee = employeeDao.findById(employeeId);

        if (employee == null) {
            throw new AppException(ErrorCode.USER_NOT_EXISTS);
        }

        Employee oldEmployee = new Employee(employee);
        logger.info(msg.append("|employeeExisted=true|oldEmployee=").append(oldEmployee).toString());

        // Update từng field nếu có giá trị

        if (request.getUsername() != null) {
            employee.setUsername(request.getUsername());
        }

        if (request.getFullName() != null) {
            employee.setFullName(request.getFullName());
        }

        if (request.getEmail() != null) {
            employee.setEmail(request.getEmail());
        }

        if (request.getPhone() != null) {
            employee.setPhone(request.getPhone());
        }

        if (request.getDepartment() != null) {
            employee.setDepartment(request.getDepartment());
        }

        if (request.getRole() != null) {
            employee.setRole(request.getRole());
        }

        employeeDao.save(employee);
        logger.info(msg.append("|updateSuccess=true|newEmployee=").append(employee).toString());

        // Luu thong tin user vao redis
        redisEmployeeInfo.opsForValue().set("employee:" + employee.getId(), toEmployeeInfo(employee));
        logger.info(msg.append("|updateOnRedis=true").toString());

        // Tao log va push vao queue
        logForAudit.forEmployeeActionLog(AuditAction.EDIT_EMPLOYEE, TargetType.EMPLOYEE, oldEmployee, employee);
        logger.info(msg.append("|pushLog=true").toString());


        return toEmployeeResponse(employee);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public EmployeeResponse getEmployeeById(String id) {
        Employee employee = employeeDao.findById(id);

        if (employee == null) {
            throw new AppException(ErrorCode.USER_NOT_EXISTS);
        }

        // Luu thong tin user vao redis
        redisEmployeeInfo.opsForValue().set("employee:" + employee.getId(), toEmployeeInfo(employee));

        return toEmployeeResponse(employee);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public EmployeeResponse getEmployeeByIdFromRedis(String id) {
        String userKey = "employee:" + id;

        EmployeeInfo employeeInfo = redisEmployeeInfo.opsForValue().get(userKey);
        if (employeeInfo == null) {
            return getEmployeeById(id);
        }

        return toEmployeeResponse2(employeeInfo);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public List<EmployeeResponse> getAllEmployee() {
        return employeeDao.findAll()
                .stream().map(this::toEmployeeResponse)
                .collect(Collectors.toList());
    }

    @PreAuthorize("hasRole('ADMIN')")
    public List<EmployeeResponse> getEmployeePagination(int page, int size, String sortBy) {
        return employeeDao.findAllPaging(page, size, sortBy)
                .stream().map(this::toEmployeeResponse)
                .collect(Collectors.toList());
    }

    @PreAuthorize("hasRole('ADMIN')")
    public List<EmployeeResponse> getEmployeePaginationRedis(int page) {
        List<String> employeePage = redisEmployeePage.opsForList().range("employee_" + page, 0, -1);

        if (employeePage == null || employeePage.isEmpty()) {
            return getEmployeePagination(page, 10, "full_name");
        }

        return employeePage.stream()
                .map(id -> redisEmployeeInfo.opsForValue().get("employee:" + id))
                .filter(Objects::nonNull)
                .map(this::toEmployeeResponse2)
                .collect(Collectors.toList());
    }

    @PreAuthorize("hasRole('ADMIN')")
    public EmployeeResponse getByFullName(String fullName) {
        return toEmployeeResponse(employeeDao.findByFullName(fullName));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public int deleteEmployeeById(String id) {
        StringBuilder msg = new StringBuilder();
        msg.append("|EmployeeService|deleteEmployeeById|employeeId=").append(id);

        logger.info(msg.toString());

        Employee employee = employeeDao.findById(id);
        if (employee == null) {
            throw new AppException(ErrorCode.USER_NOT_EXISTS);
        }

        logger.info(msg.append("|employee=").append(employee).toString());

        // Delete employee
        int updatedRow = employeeDao.deleteById(id);
        logger.info(msg.append("|updatedRow=").append(updatedRow).toString());

        // Tao log va push vao queue
        logForAudit.forEmployeeActionLog(AuditAction.DELETE_EMPLOYEE, TargetType.EMPLOYEE, employee, null);
        logger.info(msg.append("|pushDeleteEmployeeLogs=true").toString());

        return updatedRow;
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void deleteAll() {
        employeeDao.deleteAll();
    }

    private EmployeeInfo toEmployeeInfo(Employee employee) {
        return EmployeeInfo.builder()
                .id(employee.getId())
                .username(employee.getUsername())
                .fullName(employee.getFullName())
                .email(employee.getEmail())
                .phone(employee.getPhone())
                .department(employee.getDepartment())
                .role(employee.getRole())
                .employeeStatus(employee.getEmployeeStatus())
                .createAt(employee.getCreateAt())
                .build();
    }

    private EmployeeResponse toEmployeeResponse(Employee employee) {
        LocalDateTime createAt =
                employee.getCreateAt().atZone(ZoneId.of("Asia/Ho_Chi_Minh"))
                        .toLocalDateTime();

        return EmployeeResponse.builder()
                .id(employee.getId())
                .username(employee.getUsername())
                .fullName(employee.getFullName())
                .email(employee.getEmail())
                .phone(employee.getPhone())
                .department(employee.getDepartment())
                .role(employee.getRole())
                .employeeStatus(employee.getEmployeeStatus())
                .createAt(createAt)
                .build();
    }

    private EmployeeResponse toEmployeeResponse2(EmployeeInfo employeeInfo) {
        LocalDateTime createAt =
                employeeInfo.getCreateAt().atZone(ZoneId.of("Asia/Ho_Chi_Minh"))
                        .toLocalDateTime();

        return EmployeeResponse.builder()
                .id(employeeInfo.getId())
                .username(employeeInfo.getUsername())
                .fullName(employeeInfo.getFullName())
                .email(employeeInfo.getEmail())
                .phone(employeeInfo.getPhone())
                .department(employeeInfo.getDepartment())
                .role(employeeInfo.getRole())
                .employeeStatus(employeeInfo.getEmployeeStatus())
                .createAt(createAt)
                .build();
    }
}
