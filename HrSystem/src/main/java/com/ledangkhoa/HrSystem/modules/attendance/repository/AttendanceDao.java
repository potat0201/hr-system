package com.ledangkhoa.HrSystem.modules.attendance.repository;

import com.ledangkhoa.HrSystem.common.repository.BaseRepository;
import com.ledangkhoa.HrSystem.modules.attendance.entity.Attendance;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.logging.Logger;

@Repository
public class AttendanceDao extends BaseRepository<Attendance> {
    Logger logger;

    public AttendanceDao(NamedParameterJdbcTemplate jdbcTemplate) {
        super(jdbcTemplate, Attendance.ROW_MAPPER, "attendance", "id");
    }

    public Attendance save(Attendance attendance) {

        String sql = "INSERT INTO attendance " +
                "(id, user_id, attendance_date, check_in_time, check_out_time, " +
                "attendance_status, created_at, updated_at) " +
                "VALUES (:id, :userId, :attendanceDate, :checkInTime, :checkOutTime, " +
                ":attendanceStatus, :createdAt, :updatedAt)";

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", attendance.getId())
                .addValue("userId", attendance.getUserId())
                .addValue("attendanceDate", attendance.getAttendanceDate())
                .addValue("checkInTime",
                        attendance.getCheckInTime() != null
                                ? Timestamp.from(attendance.getCheckInTime())
                                : null)
                .addValue("checkOutTime",
                        attendance.getCheckOutTime() != null
                                ? Timestamp.from(attendance.getCheckOutTime())
                                : null)
                .addValue("attendanceStatus",
                        attendance.getAttendanceStatus() != null
                                ? attendance.getAttendanceStatus().name()
                                : null)
                .addValue("createdAt",
                        attendance.getCreatedAt() != null
                                ? Timestamp.from(attendance.getCreatedAt())
                                : null)
                .addValue("updatedAt",
                        attendance.getUpdatedAt() != null
                                ? Timestamp.from(attendance.getUpdatedAt())
                                : null);

        jdbcTemplate.update(sql, params);

        return attendance;
    }

    public int checkout(String attendanceId) {
        String sql = "UPDATE attendance " +
                "SET check_out_time = :curTime, updated_at = :curTime " +
                "WHERE id = :attendanceId";

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("attendanceId", attendanceId)
                .addValue("curTime", Instant.now());

        return jdbcTemplate.update(sql, params);
    }

    public List<Attendance> getAttendance(LocalDate from, LocalDate to, String userId) {
        String sql;

        if (to == null) {
            sql = "SELECT * FROM attendance " +
                    "WHERE user_id = :userId AND attendance_date = :from";

            MapSqlParameterSource params = new MapSqlParameterSource()
                    .addValue("from", from)
                    .addValue("userId", userId);

            return jdbcTemplate.query(sql, params, Attendance.ROW_MAPPER);
        } else {
            sql = "SELECT * FROM attendance " +
                    "WHERE user_id = :userId AND attendance_date BETWEEN :from AND :to";

            MapSqlParameterSource params = new MapSqlParameterSource()
                    .addValue("userId", userId)
                    .addValue("from", from)
                    .addValue("to", to);

            return jdbcTemplate.query(sql, params, Attendance.ROW_MAPPER);
        }
    }

    public List<Attendance> getAttendanceOfDay(LocalDate from, LocalDate to) {
        String sql;

        if (to == null) {
            sql = "SELECT * FROM attendance " +
                    "WHERE attendance_date = :from";

            MapSqlParameterSource params = new MapSqlParameterSource()
                    .addValue("from", from);

            return jdbcTemplate.query(sql, params, Attendance.ROW_MAPPER);
        } else {
            sql = "SELECT * FROM attendance " +
                    "WHERE attendance_date BETWEEN :from AND :to";

            MapSqlParameterSource params = new MapSqlParameterSource()
                    .addValue("from", from)
                    .addValue("to", to);

            return jdbcTemplate.query(sql, params, Attendance.ROW_MAPPER);
        }
    }
}
