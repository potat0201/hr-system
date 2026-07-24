package com.ledangkhoa.HrSystem.scheduler.cache;

import com.ledangkhoa.HrSystem.common.constant.AttendanceStatus;
import com.ledangkhoa.HrSystem.common.exception.AppException;
import com.ledangkhoa.HrSystem.common.exception.ErrorCode;
import com.ledangkhoa.HrSystem.modules.attendance.entity.Attendance;
import com.ledangkhoa.HrSystem.modules.attendance.repository.AttendanceDao;
import com.ledangkhoa.HrSystem.modules.employee.entity.Employee;
import com.ledangkhoa.HrSystem.modules.employee.repository.EmployeeDao;
import com.ledangkhoa.HrSystem.modules.late.entity.LateRequest;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.slf4j.Logger;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor

public class AttendanceSchedule {
    Logger logger;
    RedisTemplate<String, Attendance> redisAttendance;
    EmployeeDao employeeDao;
    AttendanceDao attendanceDao;

    @Scheduled(cron = "0 0 23 * * *", zone = "Asia/Ho_Chi_Minh")
    public void checkAbsent() {
        employeeDao.findAll()
                .forEach(employee -> {
                    String key = "attendance:" + employee.getId();

                    Attendance attendance = redisAttendance.opsForValue().get(key);

                    if (attendance == null) {
                        Attendance absentEmployee = Attendance.builder()
                                .id(UUID.randomUUID().toString())
                                .userId(employee.getId())
                                .attendanceDate(LocalDate.now())
                                .attendanceStatus(AttendanceStatus.ABSENT)
                                .checkInTime(null)
                                .checkOutTime(null)
                                .createdAt(Instant.now())
                                .updatedAt(Instant.now())
                                .build();
                        logger.info("|AttendanceSchedule|checkAbsent|absentEmployee={}", absentEmployee);

                        attendanceDao.save(absentEmployee);
                    }
                });
    }
}
