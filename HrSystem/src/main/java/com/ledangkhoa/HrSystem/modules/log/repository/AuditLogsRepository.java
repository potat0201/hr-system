package com.ledangkhoa.HrSystem.modules.log.repository;

import com.ledangkhoa.HrSystem.modules.log.entity.AuditLogs;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AuditLogsRepository extends MongoRepository<AuditLogs, String> {

}
