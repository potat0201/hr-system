package com.ledangkhoa.HrSystem.component_test;

import com.ledangkhoa.HrSystem.common.constant.LateRequestStatus;
import com.ledangkhoa.HrSystem.modules.late.entity.LateRequest;
import com.ledangkhoa.HrSystem.modules.late.repository.LateRequestDao;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.jdbc.DataJdbcTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.test.context.jdbc.Sql;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@JdbcTest
@Import(LateRequestDao.class)
@Sql("/insert_user.sql")

public class LateRequestDaoTest {
    @Autowired
    private LateRequestDao lateRequestDao;

    @Autowired
    private NamedParameterJdbcTemplate jdbcTemplate;

    @Test
    @DisplayName("Save Late Request")
    public void saveLateRequest() {
        // Given
        LateRequest request = LateRequest.builder()
                .id("1")
                .userId("1")
                .requestDate(LocalDate.now())
                .reason("Late due to traffic")
                .lateRequestStatus(LateRequestStatus.PENDING)
                .approvedBy(null)
                .approvedAt(Instant.now())
                .createdAt(Instant.now())
                .build();

        lateRequestDao.save(request);

        // When
        LateRequest res = lateRequestDao.findById("1");

        // Then
        assertThat(res.getUserId()).isEqualTo("1");
    }

    @Test
    @DisplayName("Get All of User")
    public void getAllOfUser() {
        // Given
        String userId = "user1";
        lateRequestDao.getAllOfUser(1, 5, userId);

        LateRequest request1 = LateRequest.builder()
                .id("1")
                .userId("1")
                .requestDate(LocalDate.now())
                .reason("Late due to traffic jam")
                .lateRequestStatus(LateRequestStatus.PENDING)
                .approvedBy(null)
                .approvedAt(Instant.now())
                .createdAt(Instant.now().minusSeconds(3600))
                .build();

        LateRequest request2 = LateRequest.builder()
                .id("2")
                .userId("1")
                .requestDate(LocalDate.now().minusDays(1))
                .reason("Overslept in the morning")
                .lateRequestStatus(LateRequestStatus.PENDING)
                .approvedBy(null)
                .approvedAt(Instant.now())
                .createdAt(Instant.now().minusSeconds(7200))
                .build();

        LateRequest request3 = LateRequest.builder()
                .id("3")
                .userId("1")
                .requestDate(LocalDate.now().minusDays(2))
                .reason("Car broke down on the way")
                .lateRequestStatus(LateRequestStatus.APPROVED)
                .approvedBy(null)
                .approvedAt(Instant.now())
                .createdAt(Instant.now().minusSeconds(10800))
                .build();

        LateRequest request4 = LateRequest.builder()
                .id("4")
                .userId("1")
                .requestDate(LocalDate.now().minusDays(3))
                .reason("Heavy rain caused delay")
                .lateRequestStatus(LateRequestStatus.REJECTED)
                .approvedBy(null)
                .approvedAt(Instant.now())
                .createdAt(Instant.now().minusSeconds(14400))
                .build();

        LateRequest request5 = LateRequest.builder()
                .id("5")
                .userId("1")
                .requestDate(LocalDate.now().minusDays(4))
                .reason("Public transport was delayed")
                .lateRequestStatus(LateRequestStatus.PENDING)
                .approvedBy(null)
                .approvedAt(Instant.now())
                .createdAt(Instant.now().minusSeconds(18000))
                .build();

        lateRequestDao.save(request1);
        lateRequestDao.save(request2);
        lateRequestDao.save(request3);
        lateRequestDao.save(request4);
        lateRequestDao.save(request5);

        // When
        List<LateRequest> listOfUser = lateRequestDao.getAllOfUser(1, 5, "1");

        assertThat(listOfUser.size()).isEqualTo(5);
        assertThat((int) listOfUser.stream().filter(lateRequest -> lateRequest.getReason().equals("Public transport was delayed")).count()).isEqualTo(1);

    }
}
