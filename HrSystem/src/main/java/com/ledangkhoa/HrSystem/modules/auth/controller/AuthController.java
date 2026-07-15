package com.ledangkhoa.HrSystem.modules.auth.controller;

import com.ledangkhoa.HrSystem.common.response.ApiResponse;
import com.ledangkhoa.HrSystem.modules.auth.dto.request.IntrospectRequest;
import com.ledangkhoa.HrSystem.modules.auth.dto.request.LoginRequest;
import com.ledangkhoa.HrSystem.modules.auth.dto.request.LogoutRequest;
import com.ledangkhoa.HrSystem.modules.auth.dto.request.RefreshTokenRequest;
import com.ledangkhoa.HrSystem.modules.auth.dto.response.AuthenticationResponse;
import com.ledangkhoa.HrSystem.modules.auth.dto.response.IntrospectResponse;
import com.ledangkhoa.HrSystem.modules.auth.service.AuthenticationService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.nimbusds.jose.JOSEException;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.text.ParseException;


@RestController
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor

@RequestMapping("/auth")
public class AuthController {
    AuthenticationService authenticationService;
    Logger logger;

    @PostMapping("/login")
    ApiResponse<AuthenticationResponse> login(@Validated @RequestBody LoginRequest request) {
        StringBuilder msg = new StringBuilder();
        msg.append("|AuthController|login|request=").append(request.toString());

        logger.info(msg.toString());

        AuthenticationResponse res = authenticationService.login(request);

        msg.append("|response=").append(res.toString());

        logger.info(msg.toString());

        return ApiResponse.<AuthenticationResponse>builder()
                .message("Login successful")
                .result(res)
                .traceId(MDC.get("traceId"))
                .build();
    }

    @PostMapping("/introspect")
    ApiResponse<IntrospectResponse> introspect(@RequestBody IntrospectRequest request) throws ParseException, JOSEException {
        StringBuilder msg = new StringBuilder();
        msg.append("|AuthController|introspect|request=").append(request.toString());

        logger.info(msg.toString());

        IntrospectResponse res = authenticationService.introspect(request);

        msg.append("|response=").append(res.toString());

        logger.info(msg.toString());

        return ApiResponse.<IntrospectResponse>builder()
                .message("Introspect successful")
                .result(res)
                .traceId(MDC.get("traceId"))
                .build();
    }

    @PostMapping("/refresh-token")
    ApiResponse<AuthenticationResponse> refreshToken(@RequestBody RefreshTokenRequest request) {
        StringBuilder msg = new StringBuilder();
        msg.append("|AuthController|refreshToken|request=").append(request.toString());

        logger.info(msg.toString());

        AuthenticationResponse res = authenticationService.refreshToken(request);

        msg.append("|response=").append(res.toString());

        logger.info(msg.toString());

        return ApiResponse.<AuthenticationResponse>builder()
                .message("Introspect successful")
                .result(res)
                .traceId(MDC.get("traceId"))
                .build();
    }

    @SecurityRequirement(name = "bearerAuth")
    @PostMapping("/logout")
    ApiResponse<Boolean> logout (@RequestBody LogoutRequest request) {
        StringBuilder msg = new StringBuilder();
        msg.append("|AuthController|logout|request=").append(request.toString());

        logger.info(msg.toString());

        boolean res = authenticationService.logout(request);

        msg.append("|response=").append(res);

        logger.info(msg.toString());

        return ApiResponse.<Boolean>builder()
                .message("Introspect successful")
                .result(res)
                .traceId(MDC.get("traceId"))
                .build();
    }
}
