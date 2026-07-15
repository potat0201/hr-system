package com.ledangkhoa.HrSystem.modules.attendance.dto.request;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder

public class GetAttendanceRequest {
    LocalDate from;
    LocalDate to;
}
