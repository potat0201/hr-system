package com.ledangkhoa.HrSystem.modules.log.entity;

import com.ledangkhoa.HrSystem.common.constant.AttendanceAction;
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

@Document
public class AttendanceLogs {
    @Id
    String id;
    String userId;
    String username;

    AttendanceAction attendanceAction;
    Instant timestamp;
}
