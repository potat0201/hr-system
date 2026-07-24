package com.ledangkhoa.HrSystem.modules.late.repository;

import com.ledangkhoa.HrSystem.common.constant.LateRequestStatus;
import com.ledangkhoa.HrSystem.common.repository.BaseRepository;
import com.ledangkhoa.HrSystem.modules.late.dto.response.LateRequestStatusOfUser;
import com.ledangkhoa.HrSystem.modules.late.entity.LateRequest;
import org.slf4j.Logger;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public class LateRequestDao extends BaseRepository<LateRequest> {
    Logger logger;

    public LateRequestDao(NamedParameterJdbcTemplate jdbcTemplate) {
        super(jdbcTemplate, LateRequest.ROW_MAPPER, "late_request", "id");
    }

    public LateRequest save(LateRequest lateRequest) {
        String sql = "INSERT INTO late_request " +
                "(id, user_id, request_date, reason, late_request_status, approved_by, approved_at, created_at) " +
                "VALUES (:id, :userId, :requestDate, :reason, :lateRequestStatus, :approvedBy, :approvedAt, :createdAt)";

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", lateRequest.getId())
                .addValue("userId", lateRequest.getUserId())
                .addValue("requestDate", lateRequest.getRequestDate())
                .addValue("reason", lateRequest.getReason())
                // Chuyển Enum thành String để lưu vào database một cách an toàn
                .addValue("lateRequestStatus", lateRequest.getLateRequestStatus() != null ?
                        lateRequest.getLateRequestStatus().name() : null)
                .addValue("approvedBy", lateRequest.getApprovedBy())
                .addValue("approvedAt", lateRequest.getApprovedAt())
                .addValue("createdAt", lateRequest.getCreatedAt());

        jdbcTemplate.update(sql, params);

        return lateRequest;
    }

    public LateRequestStatusOfUser getLateRequestStatus(String userId) {
        // Thêm ORDER BY CASE vào SQL
        String sql = "SELECT * FROM late_request " +
                "WHERE user_id = :userId AND request_date = CURDATE() " +
                "ORDER BY CASE late_request_status " +
                "WHEN 'APPROVED' THEN 1 " +
                "WHEN 'REJECTED' THEN 2 " +
                "WHEN 'PENDING' THEN 3 " +
                "ELSE 4 END ASC";

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("userId", userId);

        List<LateRequest> listRequest = jdbcTemplate.query(sql, params, LateRequest.ROW_MAPPER);

        if (listRequest.isEmpty()) {
            return null;
        }

        LateRequest topPriorityRequest = listRequest.get(0);
        LateRequestStatus status = topPriorityRequest.getLateRequestStatus();

        if (status == LateRequestStatus.APPROVED ||
                status == LateRequestStatus.REJECTED ||
                status == LateRequestStatus.PENDING) {

            return LateRequestStatusOfUser.builder()
                    .status(status)
                    .build();
        }

        return null;
    }

    public LateRequest getPendingRequest(String userId) {
        String sql = "SELECT * " +
                "FROM late_request " +
                "WHERE user_id = :userId AND request_date = CURDATE() AND late_request_status = 'PENDING'";

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("userId", userId);

        return jdbcTemplate.queryForObject(sql, params, LateRequest.ROW_MAPPER);
    }

    public int cancelLateRequest(String userId) {
        String sql = "UPDATE late_request " +
                "SET late_request_status = 'CANCELLED'" +
                "WHERE user_id = :userId AND request_date = CURDATE() AND late_request_status = 'PENDING'";

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("userId", userId);

        return jdbcTemplate.update(sql, params);
    }

    public List<LateRequest> getAllOfUser(int page, int limit, String userId) {
        int offset = 0;

        if (page > 0) {
            offset = (page - 1) * limit;
        }

        String sql = "SELECT * " +
                "FROM late_request " +
                "WHERE user_id = :userId " +
                "ORDER BY created_at DESC " +
                "LIMIT :limit OFFSET :offset ";

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("userId", userId)
                .addValue("limit", limit)
                .addValue("offset", offset);

        return jdbcTemplate.query(sql, params, LateRequest.ROW_MAPPER);
    }

    public List<LateRequest> getAllByDate(int page, int limit, String date) {
        int offset = 0;

        if (page > 0) {
            offset = (page - 1) * limit;
        }

        LocalDate localDate = LocalDate.parse(date);

        String sql = "SELECT * " +
                "FROM late_request " +
                "WHERE request_date = :localDate " +
                "ORDER BY created_at DESC " +
                "LIMIT :limit OFFSET :offset ";

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("localDate", localDate)
                .addValue("limit", limit)
                .addValue("offset", offset);

        return jdbcTemplate.query(sql, params, LateRequest.ROW_MAPPER);
    }

    public int approveLateRequest (String userId) {
        String sql = "UPDATE late_request " +
                "SET late_request_status = 'APPROVED' " +
                "WHERE user_id = :userId AND request_date = CURDATE() AND late_request_status = 'PENDING'";

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("userId", userId);

        return jdbcTemplate.update(sql, params);
    }

    public int rejectLateRequest (String userId) {
        String sql = "UPDATE late_request " +
                "SET late_request_status = 'REJECTED' " +
                "WHERE user_id = :userId AND request_date = CURDATE() AND late_request_status = 'PENDING'";

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("userId", userId);

        return jdbcTemplate.update(sql, params);
    }

    public void deleteAll() {
        String sql = "DELETE FROM late_request";
        MapSqlParameterSource params = new MapSqlParameterSource();

        jdbcTemplate.update(sql, params);
    }
}
