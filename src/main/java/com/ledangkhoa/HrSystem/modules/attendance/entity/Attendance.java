package com.ledangkhoa.HrSystem.modules.attendance.entity;

import com.ledangkhoa.HrSystem.common.constant.AttendanceStatus;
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

public class Attendance {
    String id;
    String userId;
    LocalDate attendanceDate;
    Instant checkInTime;
    Instant checkOutTime;
    AttendanceStatus attendanceStatus;
    Instant createdAt;
    Instant updatedAt;

    public static final RowMapper<Attendance> ROW_MAPPER = (rs, rowNum) -> {
        Attendance attendance = new Attendance();

        attendance.setId(rs.getString("id"));
        attendance.setUserId(rs.getString("user_id"));

        attendance.setAttendanceDate(
                rs.getObject("attendance_date", LocalDate.class)
        );

        Timestamp ts = rs.getTimestamp("check_in_time");
        if (ts != null) {
            attendance.setCheckInTime(ts.toInstant());
        }

        Timestamp ts1 = rs.getTimestamp("check_out_time");
        if (ts1 != null) {
            attendance.setCheckOutTime(ts1.toInstant());
        }

        attendance.setAttendanceStatus(
                AttendanceStatus.valueOf(rs.getString("attendance_status"))
        );

        Timestamp ts2 = rs.getTimestamp("created_at");
        if (ts2 != null) {
            attendance.setCreatedAt(ts2.toInstant());
        }

        Timestamp ts3 = rs.getTimestamp("updated_at");
        if (ts3 != null) {
            attendance.setUpdatedAt(ts3.toInstant());
        }

        return attendance;
    };
}
