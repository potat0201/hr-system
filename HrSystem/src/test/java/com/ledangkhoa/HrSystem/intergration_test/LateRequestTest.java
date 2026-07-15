package com.ledangkhoa.HrSystem.intergration_test;

import com.ledangkhoa.HrSystem.common.constant.EmployeeStatus;
import com.ledangkhoa.HrSystem.common.constant.Role;
import com.ledangkhoa.HrSystem.modules.auth.dto.request.LoginRequest;
import com.ledangkhoa.HrSystem.modules.employee.dto.request.CreateEmployeeRequest;
import com.ledangkhoa.HrSystem.modules.employee.entity.Employee;
import com.ledangkhoa.HrSystem.modules.employee.repository.EmployeeDao;
import com.ledangkhoa.HrSystem.modules.employee.service.EmployeeService;
import com.ledangkhoa.HrSystem.modules.late.dto.request.CreateLateRequest;
import com.ledangkhoa.HrSystem.modules.late.entity.LateRequest;
import com.ledangkhoa.HrSystem.modules.log.repository.AttendanceLogsRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import com.nimbusds.jose.JWSAlgorithm;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static com.nimbusds.jose.JWSAlgorithm.HS512;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")

public class LateRequestTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockBean
    private AttendanceLogsRepository attendanceLogsRepository;

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmployeeDao employeeDao;

    private String currentUserId;

    @BeforeEach
    @Order(1)
    void createAdmin() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "system_setup", // Tên ảo
                        null,
                        Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN")) // Ép quyền Admin
                )
        );

        employeeService.deleteAll();

        String currentAdminId = UUID.randomUUID().toString();

        Employee admin = Employee.builder()
                .id(currentAdminId)
                .username("admin1")
                .password(passwordEncoder.encode("khoa2005"))
                .fullName("Le Dang Khoa")
                .email("khoa123@gmail.com")
                .phone("0323494658")
                .department("IT")
                .role(Role.ADMIN)
                .employeeStatus(EmployeeStatus.ACTIVE)
                .createAt(Instant.now())
                .build();

        employeeDao.save(admin);

        Jwt mockJwt = Jwt.withTokenValue("mock-token-value-just-for-test")
                .header("alg", "HS512")
                .subject(currentAdminId)
                .issuer("vtm.com")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plus(900, ChronoUnit.SECONDS))
                .jti(UUID.randomUUID().toString())
                .claim("scope", "ROLE_ADMIN")
                .build();

        JwtAuthenticationToken authentication = new JwtAuthenticationToken(
                mockJwt,
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN")) // Cấp quyền Admin
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    @BeforeEach
    @Order(2)
    void setUp() {
        currentUserId = UUID.randomUUID().toString();

        CreateEmployeeRequest user = CreateEmployeeRequest.builder()
                .id(currentUserId)
                .username("employee1")
                .password("khoa2005")
                .fullName("Le Dang Khoa")
                .email("khoa1@gmail.com")
                .phone("0326594658")
                .department("IT")
                .role(Role.EMPLOYEE)
                .build();

        employeeService.createEmployee(user);

        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Create and Approve Late Request")
    public void createAndUpdateApproveLateRequest() throws Exception {
        // GIVEN
        /// login information
        LoginRequest user = LoginRequest.builder()
                .username("employee1")
                .password("khoa2005")
                .build();
        String userRequest = objectMapper.writeValueAsString(user);

        LoginRequest admin = LoginRequest.builder()
                .username("admin1")
                .password("khoa2005")
                .build();
        String adminRequest = objectMapper.writeValueAsString(admin);

        /// login
        String userResponse = mockMvc.perform(post("/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(userRequest))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String userToken = JsonPath.read(userResponse, "$.result.accessToken");

        String adminResponse = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(adminRequest))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String adminToken = JsonPath.read(adminResponse, "$.result.accessToken");

        // When
        /// create late request
        CreateLateRequest request = CreateLateRequest.builder()
                .reason("I like")
                .build();
        String lateString = objectMapper.writeValueAsString(request);

        mockMvc.perform(post("/late")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + userToken)
                .content(lateString)
        ).andExpect(status().isOk());

        /// approve late request
        mockMvc.perform(get("/late/approve")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + adminToken)
                .param("userId", currentUserId)
        ).andExpect(status().isOk());

        /// Get late request
        String lateRequestResult = mockMvc.perform(get("/late/get-list-of-user")
                .header("Authorization", "Bearer " + userToken)
                .param("page", "1")
                .param("limit", "5")
        )
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        JsonNode rootNode = objectMapper.readTree(lateRequestResult);
        JsonNode resultNode = rootNode.get("result");

        List<LateRequest> lateRequests = objectMapper.convertValue(
                resultNode,
                new TypeReference<List<LateRequest>>() {}
        );

        // Then
        assertThat(lateRequests.get(0).getLateRequestStatus().name()).isEqualTo("APPROVED");
    }

    public void attendanceFlow() throws Exception {
        // GIVEN
        /// login information
        LoginRequest user = LoginRequest.builder()
                .username("employee1")
                .password("khoa2005")
                .build();
        String userRequest = objectMapper.writeValueAsString(user);

        LoginRequest admin = LoginRequest.builder()
                .username("admin1")
                .password("khoa2005")
                .build();
        String adminRequest = objectMapper.writeValueAsString(admin);

        /// login
        String userResponse = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userRequest))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String userToken = JsonPath.read(userResponse, "$.result.accessToken");

        String adminResponse = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(adminRequest))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String adminToken = JsonPath.read(adminResponse, "$.result.accessToken");

        // When

    }
}
