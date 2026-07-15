package com.ledangkhoa.HrSystem.modules.late.controller;

import com.ledangkhoa.HrSystem.common.response.ApiResponse;
import com.ledangkhoa.HrSystem.modules.late.dto.request.CreateLateRequest;
import com.ledangkhoa.HrSystem.modules.late.entity.LateRequest;
import com.ledangkhoa.HrSystem.modules.late.service.LateRequestService;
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

@RequestMapping("/late")
@SecurityRequirement(name = "bearerAuth")
public class LateRequestController {
    LateRequestService lateRequestService;
    Logger logger;

    @PostMapping
    public ApiResponse<LateRequest> createLateRequest(@RequestBody CreateLateRequest request) {
        StringBuilder msg = new StringBuilder();
        msg.append("|LateRequestController|createLateRequest|request=").append(request);
        logger.info(msg.toString());

        LateRequest res = lateRequestService.createLateRequest(request);
        logger.info(msg.append("|response=").append(res).toString());

        return ApiResponse.<LateRequest>builder()
                .message("Create late request success")
                .traceId(MDC.get("traceId"))
                .result(res)
                .build();
    }

    @GetMapping("/cancel")
    public ApiResponse<Boolean> cancelLateRequest() {
        StringBuilder msg = new StringBuilder();
        msg.append("|LateRequestController|cancelLateRequest");
        logger.info(msg.toString());

        boolean res = lateRequestService.cancelLateRequest();
        logger.info(msg.append("|response=").append(res).toString());

        return ApiResponse.<Boolean>builder()
                .message("Cancel late request success")
                .result(res)
                .traceId(MDC.get("traceId"))
                .build();
    }

    @GetMapping("/approve")
    public ApiResponse<Integer> approveRequest(@RequestParam String userId) {
        StringBuilder msg = new StringBuilder();
        msg.append("|LateRequestController|approveRequest");
        logger.info(msg.toString());

        int res = lateRequestService.approveRequest(userId);
        logger.info(msg.append("|response=").append(res).toString());

        return ApiResponse.<Integer>builder()
                .message("Approve late request success")
                .result(res)
                .traceId(MDC.get("traceId"))
                .build();
    }

    @GetMapping("/reject")
    public ApiResponse<Integer> rejectRequest(@RequestParam String userId) {
        StringBuilder msg = new StringBuilder();
        msg.append("|LateRequestController|rejectRequest");
        logger.info(msg.toString());

        int res = lateRequestService.rejectRequest(userId);
        logger.info(msg.append("|response=").append(res).toString());

        return ApiResponse.<Integer>builder()
                .message("Reject late request success")
                .result(res)
                .traceId(MDC.get("traceId"))
                .build();
    }

    @GetMapping("/get-list-by-user")
    public ApiResponse<List<LateRequest>> getListLateRequestByUserId(@RequestParam int page, @RequestParam int limit, @RequestParam String userId) {
        StringBuilder msg = new StringBuilder();
        msg.append("|LateRequestController|getListLateRequestByUserId");
        logger.info(msg.toString());

        List<LateRequest> res = lateRequestService.getListLateRequestByUserId(page, limit, userId);
        logger.info(msg.append("|response=LONG").toString());

        return ApiResponse.<List<LateRequest>>builder()
                .message("Get(by id) late request success")
                .result(res)
                .traceId(MDC.get("traceId"))
                .build();
    }

    @GetMapping("/get-list-of-user")
    public ApiResponse<List<LateRequest>> getListLateRequestOfUser(@RequestParam int page, @RequestParam int limit) {
        StringBuilder msg = new StringBuilder();
        msg.append("|LateRequestController|getListLateRequestOfUser");
        logger.info(msg.toString());

        List<LateRequest> res = lateRequestService.getListLateRequestOfUser(page, limit);
        logger.info(msg.append("|response=LONG").toString());

        return ApiResponse.<List<LateRequest>>builder()
                .message("Get late request success")
                .result(res)
                .traceId(MDC.get("traceId"))
                .build();
    }

    @GetMapping("/get-by-date")
    public ApiResponse<List<LateRequest>> getLateRequestByDate(@RequestParam int page, @RequestParam int limit, @RequestParam String date) {
        StringBuilder msg = new StringBuilder();
        msg.append("|LateRequestController|getLateRequestByDate");
        logger.info(msg.toString());

        List<LateRequest> res = lateRequestService.getLateRequestByDate(page, limit, date);
        logger.info(msg.append("|response=LONG").toString());

        return ApiResponse.<List<LateRequest>>builder()
                .message("Get(by date) late request success")
                .result(res)
                .traceId(MDC.get("traceId"))
                .build();
    }
}
