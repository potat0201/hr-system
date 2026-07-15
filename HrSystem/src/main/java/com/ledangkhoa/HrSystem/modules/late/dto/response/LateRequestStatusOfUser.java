package com.ledangkhoa.HrSystem.modules.late.dto.response;

import com.ledangkhoa.HrSystem.common.constant.LateRequestStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder

public class LateRequestStatusOfUser {
    LateRequestStatus status;
}
