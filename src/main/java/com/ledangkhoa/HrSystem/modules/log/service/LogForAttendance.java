package com.ledangkhoa.HrSystem.modules.log.service;

import com.ledangkhoa.HrSystem.common.constant.AttendanceAction;
import com.ledangkhoa.HrSystem.modules.log.entity.AttendanceLogs;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.slf4j.Logger;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LogForAttendance {
    RabbitTemplate rabbitTemplate;
    Logger logger;

    public void log(String userId, String username, AttendanceAction attendanceAction) {
        StringBuilder msg = new StringBuilder();
        msg.append("|LogForAttendance|log|userId=").append(userId).append("|action=").append(attendanceAction);

        logger.info(msg.toString());

        AttendanceLogs attendanceLogs = AttendanceLogs.builder()
                .id(UUID.randomUUID().toString())
                .userId(userId)
                .username(username)
                .attendanceAction(attendanceAction)
                .timestamp(Instant.now())
                .build();

        logger.info(msg.append("|logs=").append(attendanceLogs).toString());

        rabbitTemplate.convertAndSend("attendance.exchange", "attendance.action", attendanceLogs);

        logger.info(msg.append("|sendMessage=successful").toString());
    }
}
