package com.ledangkhoa.HrSystem.modules.late.entity;

import com.ledangkhoa.HrSystem.common.constant.LateRequestStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.jdbc.core.RowMapper;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder

public class LateRequest {
    String id;
    String userId;
    LocalDate requestDate;
    String reason;
    LateRequestStatus lateRequestStatus;
    String approvedBy;
    Instant approvedAt;
    Instant createdAt;

    public static final RowMapper<LateRequest> ROW_MAPPER = (rs, rowNum) -> {

        LateRequest lateRequest = new LateRequest();

        lateRequest.setId(rs.getString("id"));
        lateRequest.setUserId(rs.getString("user_id"));

        lateRequest.setRequestDate(
                rs.getObject("request_date", LocalDate.class)
        );

        lateRequest.setReason(rs.getString("reason"));

        String status = rs.getString("late_request_status");
        lateRequest.setLateRequestStatus(
                status != null ? LateRequestStatus.valueOf(status) : null
        );

        lateRequest.setApprovedBy(rs.getString("approved_by"));

        Timestamp ts = rs.getTimestamp("approved_at");
        if (ts != null) {
            lateRequest.setApprovedAt(ts.toInstant());
        }

        Timestamp ts2 = rs.getTimestamp("created_at");
        if (ts != null) {
            lateRequest.setCreatedAt(ts.toInstant());
        }

        return lateRequest;
    };
}
