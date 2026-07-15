package com.ledangkhoa.HrSystem.modules.auth.service;

import com.ledangkhoa.HrSystem.common.constant.AuditAction;
import com.ledangkhoa.HrSystem.common.constant.TargetType;
import com.ledangkhoa.HrSystem.common.exception.AppException;
import com.ledangkhoa.HrSystem.common.exception.ErrorCode;
import com.ledangkhoa.HrSystem.modules.auth.dto.request.IntrospectRequest;
import com.ledangkhoa.HrSystem.modules.auth.dto.request.LoginRequest;
import com.ledangkhoa.HrSystem.modules.auth.dto.request.LogoutRequest;
import com.ledangkhoa.HrSystem.modules.auth.dto.request.RefreshTokenRequest;
import com.ledangkhoa.HrSystem.modules.auth.dto.response.AuthenticationResponse;
import com.ledangkhoa.HrSystem.modules.auth.dto.response.IntrospectResponse;
import com.ledangkhoa.HrSystem.modules.auth.entity.RefreshToken;
import com.ledangkhoa.HrSystem.modules.auth.repository.RefreshTokenDao;
import com.ledangkhoa.HrSystem.modules.employee.entity.Employee;
import com.ledangkhoa.HrSystem.modules.employee.repository.EmployeeDao;
import com.ledangkhoa.HrSystem.modules.log.service.LogForAudit;
import com.nimbusds.jose.JOSEException;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.slf4j.Logger;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.ParseException;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;


@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)

public class AuthenticationService {
    Logger logger;
    JwtService jwtService;
    EmployeeDao employeeDao;
    PasswordEncoder passwordEncoder;
    RefreshTokenDao refreshTokenDao;
    RedisTemplate<String, String> saveRevokedAccessToken;
    LogForAudit logForAudit;

    @Transactional
    public AuthenticationResponse login(LoginRequest request) {
        StringBuilder msg = new StringBuilder("|AuthenticationService|login|request=");
        msg.append(request.toString());

        logger.info(msg.toString());

        ///  Check is user existed ?
        Employee employee = employeeDao.findByUsername(request.getUsername());

        if (employee == null) {
            throw new AppException(ErrorCode.USER_NOT_EXISTS);
        }

        logger.info(msg.append("|user=").append(employee).toString());

        ///  Check is valid password
        if (!passwordEncoder.matches(request.getPassword(), employee.getPassword())) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }

        logger.info(msg.append("|loginSuccess=true").toString());

        ///  Revoke currently valid refresh token
        refreshTokenDao.revokeByUserId(employee.getId());

        ///  Create and save new refresh token
        String accessToken = jwtService.generateToken(employee);
        String refreshToken = RefreshTokenGenerator.generateRawToken();
        String deviceInfo = RefreshTokenGenerator.generateRawToken();

        RefreshToken rft = RefreshToken.builder()
                .id(UUID.randomUUID().toString())
                .userId(employee.getId())
                .tokenHash(RefreshTokenGenerator.sha256(refreshToken))
                .expiryTime(Instant.now().plus(5, ChronoUnit.DAYS))
                .revoked(false)
                .createdAt(Instant.now())
                .deviceInfo(deviceInfo)
                .build();

        refreshTokenDao.save(rft);
        logger.info(msg.append("|saveRefreshToken=successful").toString());

        /// Push log
        logForAudit.forAuthActionLog(AuditAction.LOGIN, TargetType.AUTH, employee.getId());
        logger.info(msg.append("|pushlog=true").toString());

        return AuthenticationResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .deviceInfo(deviceInfo)
                .build();
    }

    public IntrospectResponse introspect(IntrospectRequest request) throws ParseException, JOSEException {
        return IntrospectResponse.builder()
                .valid(jwtService.verifyToken(request.getAccessToken()))
                .build();
    }

    public AuthenticationResponse refreshToken(RefreshTokenRequest request) {
        StringBuilder msg = new StringBuilder("|AuthenticationService|refreshToken|request=");
        msg.append(request.toString());

        logger.info(msg.toString());

        // Kiem tra refresh token co hop le hay khong
        String tokenHash = RefreshTokenGenerator.sha256(request.getRefreshToken());
        String deviceInfo = request.getDeviceInfo();

        /// Find and revoke valid refresh token
        RefreshToken rft = refreshTokenDao.getValidToken(tokenHash, deviceInfo);
        logger.info(msg.append("|validRft=").append(rft).toString());

        refreshTokenDao.revokeRefreshToken(tokenHash);
        logger.info(msg.append("|revoked=true").toString());

        /// Generate new token
        Employee employee = employeeDao.findById(rft.getUserId());

        if (employee == null) {
            throw new AppException(ErrorCode.USER_NOT_EXISTS);
        }

        String newAccessToken = jwtService.generateToken(employee);
        String newRefreshToken = RefreshTokenGenerator.generateRawToken();

        RefreshToken newRft = RefreshToken.builder()
                .id(UUID.randomUUID().toString())
                .userId(employee.getId())
                .tokenHash(RefreshTokenGenerator.sha256(newRefreshToken))
                .expiryTime(Instant.now().plus(5, ChronoUnit.DAYS))
                .revoked(false)
                .createdAt(Instant.now())
                .deviceInfo(deviceInfo)
                .build();
        refreshTokenDao.save(newRft);
        logger.info(msg.append("|savedNewToken=true").toString());

        // push logs
        logForAudit.forAuthActionLog(AuditAction.REFRESH_TOKEN, TargetType.AUTH, employee.getId());
        logger.info(msg.append("|pushLog=true").toString());

        return AuthenticationResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .deviceInfo(deviceInfo)
                .build();
    }

    public boolean logout(LogoutRequest request) {
        StringBuilder msg = new StringBuilder("|AuthenticationService|logout|request=");
        msg.append(request.toString());

        logger.info(msg.toString());

        // Revoke access token
        saveRevokedAccessToken.opsForValue().set("logout:" + request.getAccessToken(), "REVOKED", Duration.ofMinutes(15));
        logger.info(msg.append("|revokedAccessToken=true").toString());

        // Revoke refresh token
        refreshTokenDao.revokeRefreshToken(RefreshTokenGenerator.sha256(request.getRefreshToken()));
        logger.info(msg.append("|revokedRefreshToken=true").toString());

        // Push logs
        RefreshToken refreshToken = refreshTokenDao.findByRefreshToken(RefreshTokenGenerator.sha256(request.getRefreshToken()));

        logForAudit.forAuthActionLog(AuditAction.LOGOUT, TargetType.AUTH, refreshToken.getUserId());
        logger.info(msg.append("|pushLog=true").toString());

        return true;
    }
}
