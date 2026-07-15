package com.ledangkhoa.HrSystem.modules.employee.controller;

import com.ledangkhoa.HrSystem.common.response.ApiResponse;
import com.ledangkhoa.HrSystem.modules.employee.dto.request.CreateEmployeeRequest;
import com.ledangkhoa.HrSystem.modules.employee.dto.request.UpdateEmployeeRequest;
import com.ledangkhoa.HrSystem.modules.employee.dto.response.EmployeeResponse;
import com.ledangkhoa.HrSystem.modules.employee.service.EmployeeService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor

@RequestMapping("empl")
@SecurityRequirement(name = "bearerAuth")
public class EmployeeController {
    EmployeeService employeeService;
    Logger logger;

    @PostMapping("/create")
    ApiResponse<EmployeeResponse> createEmployee (@Validated @RequestBody CreateEmployeeRequest request) {
        StringBuilder msg = new StringBuilder();
        msg.append("|EmployeeController|createEmployee|request=").append(request.toString());

        logger.info(msg.toString());

        EmployeeResponse res = employeeService.createEmployee(request);

        msg.append("|response=").append(res.toString());

        logger.info(msg.toString());

        return ApiResponse.<EmployeeResponse>builder()
                .message("Create user successfully")
                .result(res)
                .traceId(MDC.get("traceId"))
                .build();
    }

    @PutMapping("/update")
    ApiResponse<EmployeeResponse> updateEmployee (@RequestParam String id, @Validated @RequestBody UpdateEmployeeRequest request) {
        StringBuilder msg = new StringBuilder();
        msg.append("|EmployeeController|updateEmployee|request=").append(request.toString());

        logger.info(msg.toString());

        EmployeeResponse res = employeeService.updateEmployee(id, request);

        msg.append("|response=").append(res.toString());

        logger.info(msg.toString());

        return ApiResponse.<EmployeeResponse>builder()
                .message("Update user successfully")
                .result(employeeService.updateEmployee(id, request))
                .traceId(MDC.get("traceId"))
                .build();
    }

    @GetMapping("/by-id")
    ApiResponse<EmployeeResponse> getById (@RequestParam String id) {
        return ApiResponse.<EmployeeResponse>builder()
                .message("Get employee info success")
                .result(employeeService.getEmployeeByIdFromRedis(id))
                .traceId(MDC.get("traceId"))
                .build();
    }

    @GetMapping("/all")
    ApiResponse<List<EmployeeResponse>> getAll () {
        return ApiResponse.<List<EmployeeResponse>>builder()
                .message("Get all employee success")
                .result(employeeService.getAllEmployee())
                .traceId(MDC.get("traceId"))
                .build();
    }

    @GetMapping("/page")
    ApiResponse<List<EmployeeResponse>> getAllPaging(@RequestParam int page, @RequestParam int limit, @RequestParam String sortBy) {
        return ApiResponse.<List<EmployeeResponse>>builder()
                .message("Get all paging success")
                .result(employeeService.getEmployeePagination(page, limit, sortBy))
                .traceId(MDC.get("traceId"))
                .build();
    }

    @GetMapping("/hard-page")
    ApiResponse<List<EmployeeResponse>> getAllPaging(@RequestParam int page) {
        return ApiResponse.<List<EmployeeResponse>>builder()
                .message("Get all paging success")
                .result(employeeService.getEmployeePaginationRedis(page))
                .traceId(MDC.get("traceId"))
                .build();
    }

    @DeleteMapping("/del")
    ApiResponse<Integer> deleteEmployee(@RequestParam String employeeId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        System.out.println(auth.getAuthorities());

        StringBuilder msg = new StringBuilder();
        msg.append("|EmployeeController|deleteEmployee|employeeId=").append(employeeId);

        logger.info(msg.toString());

        Integer res = employeeService.deleteEmployeeById(employeeId);

        msg.append("|response=").append(res);

        logger.info(msg.toString());

        return ApiResponse.<Integer>builder()
                .message("Delete complete")
                .result(res)
                .traceId(MDC.get("traceId"))
                .build();
    }
}
