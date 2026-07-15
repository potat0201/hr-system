package com.ledangkhoa.HrSystem.modules.attendance.service;

import com.ledangkhoa.HrSystem.common.constant.AttendanceAction;
import com.ledangkhoa.HrSystem.common.constant.AttendanceStatus;
import com.ledangkhoa.HrSystem.common.constant.LateRequestStatus;
import com.ledangkhoa.HrSystem.common.exception.AppException;
import com.ledangkhoa.HrSystem.common.exception.ErrorCode;
import com.ledangkhoa.HrSystem.modules.attendance.dto.request.GetAttendanceRequest;
import com.ledangkhoa.HrSystem.modules.attendance.entity.Attendance;
import com.ledangkhoa.HrSystem.modules.attendance.repository.AttendanceDao;
import com.ledangkhoa.HrSystem.modules.employee.dto.response.EmployeeInfo;
import com.ledangkhoa.HrSystem.modules.late.entity.LateRequest;
import com.ledangkhoa.HrSystem.modules.log.service.LogForAttendance;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.slf4j.Logger;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)

public class AttendanceService {
    AttendanceDao attendanceDao;
    Logger logger;
    LogForAttendance logForAttendance;
    RedisTemplate<String, EmployeeInfo> redisEmployeeInfo;
    RedisTemplate<String, Attendance> redisTemplateAttendance;
    RedisTemplate<String, LateRequest> redisTemplateLateRequest;

    public Attendance checkin() {
        StringBuilder msg = new StringBuilder();
        msg.append("|AttendanceService|checkin");
        logger.info(msg.toString());

        /// Lay thong tin nguoi checkin tu token
        Jwt jwt = (Jwt) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String checkerId = jwt.getSubject();

        /// Check da checkin hay checkout hay chua
        String attendanceKey = "attendance:" + checkerId;
        Attendance existedAttendance = redisTemplateAttendance.opsForValue().get(attendanceKey);
        if (existedAttendance != null && (existedAttendance.getAttendanceDate().isEqual(LocalDate.now()))) {
            throw new AppException(ErrorCode.ALREADY_CHECK_IN);
        }

        EmployeeInfo checkerInfo = redisEmployeeInfo.opsForValue().get("employee:" + checkerId);

        if (checkerInfo == null) {
            logger.info(msg.append("|checkerInfo=NotFound").toString());
            throw new AppException(ErrorCode.USER_NOT_EXISTS);
        }
        logger.info(msg.append("|checkerInfo=").append(checkerInfo).toString());

        Attendance attendance = Attendance.builder()
                .id(UUID.randomUUID().toString())
                .userId(checkerId)
                .attendanceDate(LocalDate.now())
                .checkInTime(Instant.now())
                .checkOutTime(null)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        ///  Check isLate
        LateRequest lateRequest = redisTemplateLateRequest.opsForValue().get("late_request:" + checkerId);
        if (LocalTime.now().isAfter(LocalTime.of(8, 30))) {
            if (lateRequest == null ||
                    lateRequest.getRequestDate().isBefore(LocalDate.now()) ||
                    lateRequest.getLateRequestStatus().equals(LateRequestStatus.PENDING) ||
                    lateRequest.getLateRequestStatus().equals(LateRequestStatus.CANCELLED) ||
                    lateRequest.getLateRequestStatus().equals(LateRequestStatus.REJECTED)
            ) {
                attendance.setAttendanceStatus(AttendanceStatus.LATE);
            }
        } else {
            attendance.setAttendanceStatus(AttendanceStatus.PRESENT);
        }

        ///  Save DB
        attendanceDao.save(attendance);
        logger.info(msg.append("|saveDB=true").toString());

        ///  Save Redis
        redisTemplateAttendance.opsForValue().set("attendance:" + checkerId, attendance, Duration.ofDays(1));
        logger.info(msg.append("|saveRedis=true").toString());

        /// Push log
        logForAttendance.log(checkerId, checkerInfo.getUsername(), AttendanceAction.CHECK_IN);
        logger.info(msg.append("|pushLog=true").toString());

        return attendance;
    }

    public boolean checkout() {
        StringBuilder msg = new StringBuilder();
        msg.append("|AttendanceService|checkout");
        logger.info(msg.toString());

        /// Lay thong tin nguoi checkin tu token
        Jwt jwt = (Jwt) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String checkerId = jwt.getSubject();

        /// Check da checkin hay chua
        String attendanceKey = "attendance:" + checkerId;
        Attendance existedAttendance = redisTemplateAttendance.opsForValue().get(attendanceKey);
        if (existedAttendance == null ||
                !existedAttendance.getAttendanceDate().isEqual(LocalDate.now())) {
            throw new AppException(ErrorCode.NOT_CHECKIN_YET);
        }
        logger.info(msg.append("|existedAttendance=").append(existedAttendance).toString());

        /// Update DB
        attendanceDao.checkout(existedAttendance.getId());
        logger.info(msg.append("|updateDB=true").toString());

        /// Update redis
        Long ttl = redisTemplateAttendance.getExpire(attendanceKey, TimeUnit.SECONDS);

        redisTemplateAttendance.opsForValue().set(attendanceKey, existedAttendance, ttl);
        logger.info(msg.append("|updateRedis=true").toString());

        /// Push log
        EmployeeInfo employeeInfo = redisEmployeeInfo.opsForValue().get("employee:" + checkerId);

        if (employeeInfo == null) {
            throw new AppException(ErrorCode.USER_NOT_EXISTS);
        }
        logForAttendance.log(checkerId, employeeInfo.getUsername(), AttendanceAction.CHECK_OUT);
        logger.info(msg.append("|pushLog=true").toString());

        return true;
    }

    public List<Attendance> getMyAttendance(GetAttendanceRequest request) {
        /// Lay thong tin nguoi checkin tu token
        Jwt jwt = (Jwt) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String userId = jwt.getSubject();

        return attendanceDao.getAttendance(request.getFrom(), request.getTo(), userId);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public List<Attendance> getAttendanceByUserId(String userId, GetAttendanceRequest request) {
        return attendanceDao.getAttendance(request.getFrom(), request.getTo(), userId);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public List<Attendance> getAttendanceOfDate(GetAttendanceRequest request) {
        return attendanceDao.getAttendanceOfDay(request.getFrom(), request.getTo());
    }
}
