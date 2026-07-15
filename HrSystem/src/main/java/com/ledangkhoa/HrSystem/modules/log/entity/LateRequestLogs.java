package com.ledangkhoa.HrSystem.modules.log.entity;

import com.ledangkhoa.HrSystem.common.constant.LateRequestAction;
import com.ledangkhoa.HrSystem.common.constant.LateRequestStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder

@Document("late_request_logs")
public class LateRequestLogs {
    @Id
    String id;
    String lateRequestId;
    String userId;
    LateRequestAction lateRequestAction;
    LateRequestStatus lateRequestStatus;
    Instant timestamp;
}
