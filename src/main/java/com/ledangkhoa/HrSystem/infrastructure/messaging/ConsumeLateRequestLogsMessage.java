package com.ledangkhoa.HrSystem.infrastructure.messaging;

import com.ledangkhoa.HrSystem.modules.log.entity.LateRequestLogs;
import com.ledangkhoa.HrSystem.modules.log.repository.LateRequestLogsRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;


@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor

public class ConsumeLateRequestLogsMessage {
    LateRequestLogsRepository lateRequestLogsRepository;
    Logger logger;

    @RabbitListener(queues = "late_action")
    public void consumeLateLogsMessage(@Payload LateRequestLogs lateRequestLogs) {
        StringBuilder msg = new StringBuilder();
        msg.append("|ConsumeLateRequestLogsMessage|consumeLateLogsMessage|logs=").append(lateRequestLogs);
        logger.info(msg.toString());

        lateRequestLogsRepository.save(lateRequestLogs);

        logger.info(msg.append("|saveToDB=true").toString());
    }
}
