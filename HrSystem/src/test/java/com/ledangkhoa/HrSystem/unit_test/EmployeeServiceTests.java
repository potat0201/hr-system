package com.ledangkhoa.HrSystem.unit_test;

import com.ledangkhoa.HrSystem.common.constant.Role;
import com.ledangkhoa.HrSystem.modules.employee.dto.request.CreateEmployeeRequest;
import com.ledangkhoa.HrSystem.modules.employee.dto.response.EmployeeInfo;
import com.ledangkhoa.HrSystem.modules.employee.dto.response.EmployeeResponse;
import com.ledangkhoa.HrSystem.modules.employee.entity.Employee;
import com.ledangkhoa.HrSystem.modules.employee.repository.EmployeeDao;
import com.ledangkhoa.HrSystem.modules.employee.service.EmployeeService;
import com.ledangkhoa.HrSystem.modules.log.service.LogForAudit;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers; // Import bắt buộc cho DEEP_STUBS
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
public class EmployeeServiceTests {

    @Mock
    private EmployeeDao employeeDao;

    @InjectMocks
    private EmployeeService employeeService;

    @Mock
    private Logger logger;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private LogForAudit logForAudit;

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private RedisTemplate<String, EmployeeInfo> redisEmployeeInfo;

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private RedisTemplate<String, String> redisEmployeePage;

    @Test
    @DisplayName("Create User")
    public void createEmployee() {
        // GIVEN
        CreateEmployeeRequest request = CreateEmployeeRequest.builder()
                .username("khoa1")
                .password("Media@2026")
                .fullName("Le Dang Khoa")
                .email("khoa@example.com")
                .phone("0987654321")
                .department("IT")
                .role(Role.EMPLOYEE)
                .build();


        // WHEN
        EmployeeResponse res = employeeService.createEmployee(request);

        // THEN
        assertThat(res).isNotNull();
        assertThat(res.getUsername()).isEqualTo("khoa1");
        assertThat(res.getRole()).isEqualTo(Role.EMPLOYEE);

        then(employeeDao).should(times(1)).save(any(Employee.class));
    }

    @Test
    @DisplayName("Delete By Id")
    public void deleteUserById() {
        // GIVEN
        String id = "abd";
        given(employeeDao.findById(id)).willReturn(new Employee());

        // WHEN
        int res = employeeService.deleteEmployeeById(id);

        // THEN
//        assertThat(res).isEqualTo(1);

        then(employeeDao).should(times(1)).deleteById(any(String.class));
    }
}
