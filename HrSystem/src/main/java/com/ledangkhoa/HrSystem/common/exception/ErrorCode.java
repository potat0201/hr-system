package com.ledangkhoa.HrSystem.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {
    UNAUTHENTICATED(1001, "Unauthenticated", HttpStatus.UNAUTHORIZED),
    REDIS_ERROR(1002, "Redis error", HttpStatus.BAD_GATEWAY),

    // Employee error
    USERNAME_EXISTED(2001, "Username already exists", HttpStatus.BAD_REQUEST),
    EMAIL_EXISTED(2002, "Email already exists", HttpStatus.BAD_REQUEST),
    PHONE_EXISTED(2003, "Phone already exists", HttpStatus.BAD_REQUEST),
    USER_NOT_EXISTS(2004, "User doesn't exists", HttpStatus.BAD_REQUEST),

    INVALID_REFRESH_TOKEN(3001, "Invalid refresh token request", HttpStatus.BAD_REQUEST),
    INVALID_TOKEN(3002, "Retry in 2 minute", HttpStatus.CONFLICT),

    LATE_REQUEST_EXISTED(4001, "Late request already exists", HttpStatus.BAD_REQUEST),
    LATE_REQUEST_NOT_EXISTED(4002, "Late request doesn't exists", HttpStatus.BAD_REQUEST),
    LATE_REQUEST_APPROVED(4003, "Late request approved", HttpStatus.BAD_REQUEST),
    LATE_REQUEST_REJECTED(4004, "Late request rejected", HttpStatus.BAD_REQUEST),

    ALREADY_CHECK_IN(5001, "You have already checked in", HttpStatus.BAD_REQUEST),
    NOT_CHECKIN_YET(5002, "You have not checked yet", HttpStatus.BAD_REQUEST),

    ;
    private final int code;
    private final String message;
    private final HttpStatus httpStatus;

    ErrorCode(int code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }
}
