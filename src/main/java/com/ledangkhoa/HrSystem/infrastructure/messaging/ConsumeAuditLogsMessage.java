package com.ledangkhoa.HrSystem.infrastructure.messaging;

import com.ledangkhoa.HrSystem.modules.log.entity.AuditLogs;
import com.ledangkhoa.HrSystem.modules.log.repository.AuditLogsRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.slf4j.Logger;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;


@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor

public class ConsumeAuditLogsMessage {
    AuditLogsRepository auditLogsRepository;
    Logger logger;

    @RabbitListener(queues = "employee_action")
    public void consumeEmployeeActionLogs(@Payload AuditLogs auditLogs) {
        StringBuilder msg = new StringBuilder();
        msg.append("|ConsumeAuditLogsMessage|consumeEmployeeActionLogs|auditLogs=").append(auditLogs.toString());

        logger.info(msg.toString());

        auditLogsRepository.save(auditLogs);

        logger.info(msg.append("|saveEmployeeActionLogs=successful").toString());
    }

    @RabbitListener(queues = "auth_action")
    public void consumeAuthActionLogs(@Payload AuditLogs auditLogs) {
        StringBuilder msg = new StringBuilder();
        msg.append("|ConsumeAuditLogsMessage|consumeAuthActionLogs|auditLogs=").append(auditLogs.toString());

        logger.info(msg.toString());

        auditLogsRepository.save(auditLogs);

        logger.info(msg.append("|saveAuthActionLogs=successful").toString());
    }
}
