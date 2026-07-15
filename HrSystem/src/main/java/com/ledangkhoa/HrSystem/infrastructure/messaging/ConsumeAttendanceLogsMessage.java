package com.ledangkhoa.HrSystem.infrastructure.messaging;

import com.ledangkhoa.HrSystem.modules.log.entity.AttendanceLogs;
import com.ledangkhoa.HrSystem.modules.log.entity.LateRequestLogs;
import com.ledangkhoa.HrSystem.modules.log.repository.AttendanceLogsRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.slf4j.Logger;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)

public class ConsumeAttendanceLogsMessage {
    Logger logger;
    AttendanceLogsRepository attendanceLogsRepository;

    @RabbitListener(queues = "attendance_action")
    public void consumeAttendanceLogsMessage(@Payload AttendanceLogs attendanceLogs) {
        StringBuilder msg = new StringBuilder();
        msg.append("|ConsumeAttendanceLogsMessage|consumeAttendanceLogsMessage|logs=").append(attendanceLogs);
        logger.info(msg.toString());

        attendanceLogsRepository.save(attendanceLogs);

        logger.info(msg.append("|saveToDB=true").toString());
    }
}
