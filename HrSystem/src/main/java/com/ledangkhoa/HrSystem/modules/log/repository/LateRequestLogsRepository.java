package com.ledangkhoa.HrSystem.modules.log.repository;

import com.ledangkhoa.HrSystem.modules.log.entity.LateRequestLogs;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LateRequestLogsRepository extends MongoRepository<LateRequestLogs, String> {
}
