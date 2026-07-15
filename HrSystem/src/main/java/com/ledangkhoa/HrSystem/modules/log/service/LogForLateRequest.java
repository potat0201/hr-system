package com.ledangkhoa.HrSystem.modules.log.service;

import com.ledangkhoa.HrSystem.common.constant.LateRequestAction;
import com.ledangkhoa.HrSystem.common.constant.LateRequestStatus;
import com.ledangkhoa.HrSystem.modules.log.entity.LateRequestLogs;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.slf4j.Logger;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;


@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LogForLateRequest {
    RabbitTemplate rabbitTemplate;
    Logger logger;

    public void log(LateRequestAction action, LateRequestStatus status, String lateRequestId) {
        StringBuilder msg = new StringBuilder();
        msg.append("|LogForLateRequest|log|action").append(action).append("|status").append(status);
        logger.info(msg.toString());

        Jwt jwt = (Jwt) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String actorId = jwt.getSubject();
        logger.info(msg.append("|actorId=").append(actorId).toString());

        LateRequestLogs lateRequestLogs = LateRequestLogs.builder()
                .id(UUID.randomUUID().toString())
                .lateRequestId(lateRequestId)
                .userId(actorId)
                .lateRequestStatus(status)
                .lateRequestAction(action)
                .timestamp(Instant.now())
                .build();

        /// Push to queue
        rabbitTemplate.convertAndSend("late.exchange", "late.action", lateRequestLogs);
        logger.info(msg.append("|pushToQueue=true").toString());
    }
}
