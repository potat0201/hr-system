package com.ledangkhoa.HrSystem.modules.log.service;

import com.ledangkhoa.HrSystem.common.constant.AuditAction;
import com.ledangkhoa.HrSystem.common.constant.TargetType;
import com.ledangkhoa.HrSystem.common.exception.AppException;
import com.ledangkhoa.HrSystem.common.exception.ErrorCode;
import com.ledangkhoa.HrSystem.modules.employee.dto.response.EmployeeInfo;
import com.ledangkhoa.HrSystem.modules.employee.entity.Employee;
import com.ledangkhoa.HrSystem.modules.employee.repository.EmployeeDao;
import com.ledangkhoa.HrSystem.modules.log.entity.AuditLogs;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.slf4j.Logger;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor

public class LogForAudit {
    RedisTemplate<String, EmployeeInfo> redisEmployeeInfo;
    RabbitTemplate rabbitTemplate;
    Logger logger;
    EmployeeDao employeeDao;

    public void forEmployeeActionLog(AuditAction action, TargetType targetType, Employee oldEmployee, Employee newEmployee) {
        StringBuilder msg = new StringBuilder();
        msg.append("|LogForAudit|forEmployeeActionLog|action=").append(action);
        logger.info(msg.toString());

        ///  Lay thong tin cua actor
        Jwt jwt = (Jwt) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        System.out.println(jwt);
        String actorId = jwt.getSubject();
        EmployeeInfo actor = redisEmployeeInfo.opsForValue().get("employee:" + actorId);

        if (actor == null) {
            Employee employee = employeeDao.findById(actorId);
            if (employee == null) {
                throw new AppException(ErrorCode.USER_NOT_EXISTS);
            }

            actor = EmployeeInfo.builder()
                    .id(employee.getId())
                    .username(employee.getUsername())
                    .email(employee.getEmail())
                    .build();
        }
        logger.info(msg.append("|actorInfo=").append(actor).toString());

        ///  Lay id cuar target object
        String targetId;
        if (action.equals(AuditAction.CREATE_EMPLOYEE)) {
            targetId = newEmployee.getId();
        } else {
            targetId = oldEmployee.getId();
        }

        logger.info(msg.append("|targetId").append(targetId).toString());

        ///  Create and push log
        AuditLogs auditLogs = AuditLogs.builder()
                .id(UUID.randomUUID().toString())
                .actorUsername(actor.getUsername())
                .action(action)
                .targetType(targetType)
                .targetId(targetId)
                .timestamp(Instant.now())
                .oldValue(oldEmployee)
                .newValue(newEmployee)
                .build();

        logger.info(msg.append("|auditLogs=").append(auditLogs.toString()).toString());

        ///  Push message to queue
        rabbitTemplate.convertAndSend("audit.exchange", "employee.action", auditLogs);

        logger.info(msg.append("|sendMessage=successful").toString());
    }

    public void forAuthActionLog(AuditAction action, TargetType targetType, String userId) {
        StringBuilder msg = new StringBuilder();
        msg.append("|LogForAudit|forAuthActionLog").append("|actorId=").append(userId);
        logger.info(msg.toString());

        EmployeeInfo actor = redisEmployeeInfo.opsForValue().get("employee:" + userId);

        if (actor == null) {
            Employee employee = employeeDao.findById(userId);
            if (employee == null) {
                throw new AppException(ErrorCode.USER_NOT_EXISTS);
            }

            actor = EmployeeInfo.builder()
                    .id(employee.getId())
                    .username(employee.getUsername())
                    .email(employee.getEmail())
                    .build();
        }

        logger.info(msg.append("|actor=").append(actor).toString());

        AuditLogs auditLogs = AuditLogs.builder()
                .id(UUID.randomUUID().toString())
                .actorUsername(actor.getUsername())
                .action(action)
                .targetType(targetType)
                .targetId(null)
                .timestamp(Instant.now())
                .oldValue(null)
                .newValue(null)
                .build();

        logger.info(msg.append("|auditLogs=").append(auditLogs.toString()).toString());

        rabbitTemplate.convertAndSend("audit.exchange", "auth.action", auditLogs);

        logger.info(msg.append("|sendMessage=successful").toString());
    }
}
