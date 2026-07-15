package com.ledangkhoa.HrSystem.modules.late.service;

import com.ledangkhoa.HrSystem.common.constant.LateRequestAction;
import com.ledangkhoa.HrSystem.common.constant.LateRequestStatus;
import com.ledangkhoa.HrSystem.common.exception.AppException;
import com.ledangkhoa.HrSystem.common.exception.ErrorCode;
import com.ledangkhoa.HrSystem.modules.attendance.entity.Attendance;
import com.ledangkhoa.HrSystem.modules.late.dto.request.CreateLateRequest;
import com.ledangkhoa.HrSystem.modules.late.dto.response.LateRequestStatusOfUser;
import com.ledangkhoa.HrSystem.modules.late.entity.LateRequest;
import com.ledangkhoa.HrSystem.modules.late.repository.LateRequestDao;
import com.ledangkhoa.HrSystem.modules.log.service.LogForLateRequest;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.slf4j.Logger;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;


@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor

public class LateRequestService {
    Logger logger;
    LateRequestDao lateRequestDao;
    RedisTemplate<String, LateRequest> redisTemplate;
    RedisTemplate<String, Attendance> redisAttendance;
    LogForLateRequest logForLateRequest;

    public LateRequest createLateRequest(CreateLateRequest request) {
        StringBuilder msg = new StringBuilder();
        msg.append("|LateRequestService|createLateRequest|request=").append(request);
        logger.info(msg.toString());

        /// Lay thong tin nguoi checkin tu token
        Jwt jwt = (Jwt) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String userId = jwt.getSubject();

        LateRequestStatusOfUser lateRequestStatusOfUser = lateRequestDao.getLateRequestStatus(userId);
        if (lateRequestStatusOfUser != null) {
            switch(lateRequestStatusOfUser.getStatus()) {
                case APPROVED:
                    throw new AppException(ErrorCode.LATE_REQUEST_APPROVED);
                case REJECTED:
                    throw new AppException(ErrorCode.LATE_REQUEST_REJECTED);
                case PENDING:
                    throw new AppException(ErrorCode.LATE_REQUEST_EXISTED);
            }
        }
        logger.info(msg.append("|existedValidLateRequest=false").toString());

        /// Check da checkin hay chua
        Attendance attendance = redisAttendance.opsForValue().get("attendance:" + userId);
        if (attendance != null && attendance.getAttendanceDate().equals(LocalDate.now())) {
            logger.info(msg.append("|checkedIn=true").toString());
            throw new AppException(ErrorCode.ALREADY_CHECK_IN);
        }

        LateRequest lateRequest = LateRequest.builder()
                .id(UUID.randomUUID().toString())
                .userId(userId)
                .reason(request.getReason())
                .requestDate(LocalDate.now())
                .lateRequestStatus(LateRequestStatus.PENDING)
                .approvedBy(null)
                .approvedAt(null)
                .createdAt(Instant.now())
                .build();
        logger.info(msg.append("|newLateRequest=").append(lateRequest).toString());

        ///  Save vao DB
        lateRequestDao.save(lateRequest);
        logger.info(msg.append("|saveLateRequestToDB=true").toString());

        ///  Save to redis
        redisTemplate.opsForValue().set("late_request:" + userId, lateRequest, Duration.ofDays(1));
        logger.info(msg.append("|saveLateRequestToRedis=true").toString());

        ///  Push log
        logForLateRequest.log(LateRequestAction.CREATE, null, lateRequest.getUserId());
        logger.info(msg.append("|pushLog=true").toString());

        return lateRequest;
    }

    public boolean cancelLateRequest() {
        Jwt principal = (Jwt) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String userId = principal.getSubject();

        StringBuilder msg = new StringBuilder();
        msg.append("|LateRequestService|cancelLateRequest|userId=").append(userId);
        logger.info(msg.toString());

        LateRequestStatusOfUser lateRequestStatusOfUser = lateRequestDao.getLateRequestStatus(userId);
        logger.info(msg.append("|lateRequestStatus=").append(lateRequestStatusOfUser).toString());

        if (lateRequestStatusOfUser != null) {
            switch(lateRequestStatusOfUser.getStatus()) {
                case APPROVED:
                    throw new AppException(ErrorCode.LATE_REQUEST_APPROVED);
                case REJECTED:
                    throw new AppException(ErrorCode.LATE_REQUEST_REJECTED);
                case PENDING:
                    int res = lateRequestDao.cancelLateRequest(userId);
                    logger.info(msg.append("|updatedRow=").append(res).toString());

                    // Get late request
                    String lateRequestKey = "late_request:" + userId;
                    LateRequest lateRequest = redisTemplate.opsForValue().get(lateRequestKey);

                    ///  Update redis
                    Long ttl = redisTemplate.getExpire(lateRequestKey, TimeUnit.SECONDS);

                    if (lateRequest == null) {
                        throw new AppException(ErrorCode.LATE_REQUEST_NOT_EXISTED);
                    }
                    lateRequest.setLateRequestStatus(LateRequestStatus.CANCELLED);
                    redisTemplate.opsForValue().set(lateRequestKey, lateRequest, ttl);

                    ///  Push log
                    logForLateRequest.log(LateRequestAction.CANCEL, LateRequestStatus.CANCELLED, lateRequest.getId());
                    logger.info(msg.append("|pushLog").toString());

                    return res != 0;
            }
        }

        return false;
    }

    public List<LateRequest> getListLateRequestOfUser(int page, int limit) {
        Jwt principal = (Jwt) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String userId = principal.getSubject();

        StringBuilder msg = new StringBuilder();
        msg.append("|LateRequestService|getListLateRequestOfUser|userId=").append(userId);
        logger.info(msg.toString());

        return lateRequestDao.getAllOfUser(page, limit, userId);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public List<LateRequest> getListLateRequestByUserId (int page, int limit, String userId) {
        return lateRequestDao.getAllOfUser(page, limit, userId);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public int approveRequest(String userId) {
        StringBuilder msg = new StringBuilder();
        msg.append("|LateRequestService|approveRequest|userId").append(userId);
        logger.info(msg.toString());

        ///  Get late request tu Redis
        String lateKey = "late_request:" + userId;
        LateRequest lateRequest = redisTemplate.opsForValue().get(lateKey);

        if (lateRequest == null) {
            throw new AppException(ErrorCode.LATE_REQUEST_NOT_EXISTED);
        }
        logger.info(msg.append("|existsInRedis=true|lateRequest=").append(lateRequest).toString());

        /// Check lateRequest hop le hay khong(co phai trong hom nay hay khong)

        /// Update DB
        int res = lateRequestDao.approveLateRequest(userId);
        logger.info(msg.append("|updateInDB=true").toString());

        /// Update redis
        Long ttl = redisTemplate.getExpire(lateKey, TimeUnit.SECONDS);

        lateRequest.setLateRequestStatus(LateRequestStatus.APPROVED);
        redisTemplate.opsForValue().set(lateKey, lateRequest, ttl);
        logger.info(msg.append("|updateInRedis=true").toString());

        /// Push log
        logForLateRequest.log(LateRequestAction.REJECT, LateRequestStatus.REJECTED, lateRequest.getId());
        logger.info(msg.append("|pushlog=true").toString());

        return res;
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public int rejectRequest(String userId) {
        StringBuilder msg = new StringBuilder();
        msg.append("|LateRequestService|rejectRequest|userId").append(userId);
        logger.info(msg.toString());

        ///  Get late request tu Redis
        String lateKey = "late_request:" + userId;
        LateRequest lateRequest = redisTemplate.opsForValue().get(lateKey);

        if (lateRequest == null) {
            throw new AppException(ErrorCode.LATE_REQUEST_NOT_EXISTED);
        }
        logger.info(msg.append("|existsInRedis=true|lateRequest=").append(lateRequest).toString());

        /// Update DB
        int res = lateRequestDao.rejectLateRequest(userId);
        logger.info(msg.append("|updateInDB=true").toString());

        /// Update redis
        Long ttl = redisTemplate.getExpire(lateKey, TimeUnit.SECONDS);

        lateRequest.setLateRequestStatus(LateRequestStatus.REJECTED);
        redisTemplate.opsForValue().set(lateKey, lateRequest, ttl);
        logger.info(msg.append("|updateInRedis=true").toString());

        /// Push log
        logForLateRequest.log(LateRequestAction.REJECT, LateRequestStatus.REJECTED, lateRequest.getId());
        logger.info(msg.append("|pushlog=true").toString());

        return res;
    }

    @PreAuthorize("hasRole('ADMIN')")
    public List<LateRequest> getLateRequestByDate(int page, int limit, String date) {
        return lateRequestDao.getAllByDate(page, limit, date);
    }
}
