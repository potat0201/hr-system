package com.ledangkhoa.HrSystem.modules.attendance.controller;

import com.ledangkhoa.HrSystem.common.response.ApiResponse;
import com.ledangkhoa.HrSystem.modules.attendance.dto.request.GetAttendanceRequest;
import com.ledangkhoa.HrSystem.modules.attendance.entity.Attendance;
import com.ledangkhoa.HrSystem.modules.attendance.service.AttendanceService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor

@RequestMapping("/attendance")
@SecurityRequirement(name = "bearerAuth")
public class AttendanceController {
    Logger logger;
    AttendanceService attendanceService;

    @GetMapping("/check_in")
    public ApiResponse<Attendance> checkin() {
        StringBuilder msg = new StringBuilder();
        msg.append("|AttendanceController|checkin");
        logger.info(msg.toString());

        Attendance res = attendanceService.checkin();
        logger.info(msg.append("|res").append(res).toString());

        return ApiResponse.<Attendance>builder()
                .message("Check in complete for " + res.getUserId())
                .traceId(MDC.get("traceId"))
                .result(res)
                .build();
    }

    @GetMapping("check_out")
    public ApiResponse<Boolean> checkout() {
        StringBuilder msg = new StringBuilder();
        msg.append("|AttendanceController|checkout");
        logger.info(msg.toString());

        boolean res = attendanceService.checkout();
        logger.info(msg.append("|res").append(res).toString());

        return ApiResponse.<Boolean>builder()
                .message("Check out complete")
                .traceId(MDC.get("traceId"))
                .result(res)
                .build();
    }

    @PostMapping("/my_attendance")
    public ApiResponse<List<Attendance>> getMyAttendance(@RequestBody GetAttendanceRequest request) {
        return ApiResponse.<List<Attendance>>builder()
                .message("Get my attendance success")
                .traceId(MDC.get("traceId"))
                .result(attendanceService.getMyAttendance(request))
                .build();
    }

    @PostMapping("/of_user")
    public ApiResponse<List<Attendance>> getAttendanceOfUSer(@RequestParam String userId, @RequestBody GetAttendanceRequest request) {
        return ApiResponse.<List<Attendance>>builder()
                .message("Get my attendance success")
                .traceId(MDC.get("traceId"))
                .result(attendanceService.getAttendanceByUserId(userId, request))
                .build();
    }

    @PostMapping("/of_day")
    public ApiResponse<List<Attendance>> getAttendanceOfDay(@RequestBody GetAttendanceRequest request) {
        return ApiResponse.<List<Attendance>>builder()
                .message("Get my attendance success")
                .traceId(MDC.get("traceId"))
                .result(attendanceService.getAttendanceOfDate(request))
                .build();
    }
}
