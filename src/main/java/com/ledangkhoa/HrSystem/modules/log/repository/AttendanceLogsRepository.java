package com.ledangkhoa.HrSystem.modules.log.repository;

import com.ledangkhoa.HrSystem.modules.log.entity.AttendanceLogs;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AttendanceLogsRepository extends MongoRepository<AttendanceLogs, String> {

}
