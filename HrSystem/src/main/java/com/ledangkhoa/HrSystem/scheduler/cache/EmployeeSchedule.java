package com.ledangkhoa.HrSystem.scheduler.cache;

import com.ledangkhoa.HrSystem.modules.employee.entity.Employee;
import com.ledangkhoa.HrSystem.modules.employee.repository.EmployeeDao;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j

public class EmployeeSchedule {
    EmployeeDao employeeDao;
    RedisTemplate<String, String> redisTemplate;


    @Scheduled(fixedRate = 3600000)
    public void loadEmployeeCache() {
        int pageIndex = 0;

        while (true) {
            List<String> page = employeeDao
                    .findAllPaging(pageIndex, 10, "fullname")
                    .stream()
                    .map(Employee::getId)
                    .collect(Collectors.toList());

            if (page.isEmpty()) {
                break;
            }

            String pageKey = "employee_" + pageIndex;
            page.forEach(id ->
                    redisTemplate.opsForList().rightPush(pageKey, id)
            );

            // Set TTL cho list
            redisTemplate.expire(pageKey, 1, TimeUnit.HOURS);

            pageIndex++;
        }
    }
}
