package com.ledangkhoa.HrSystem.modules.log.entity;

import com.ledangkhoa.HrSystem.common.constant.AuditAction;
import com.ledangkhoa.HrSystem.common.constant.TargetType;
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

@Document(value = "audit_logs")
public class AuditLogs {
    @Id
    String id;
    String actorUsername;
    AuditAction action;
    TargetType targetType;
    String targetId;
    Instant timestamp;
    Object oldValue;
    Object newValue;
}
