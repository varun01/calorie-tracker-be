package com.demo.app.repository;

import com.demo.app.entity.RequestLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RequestLogRepository extends JpaRepository<RequestLog, Long> {
    List<RequestLog> findByEndpointOrderByCreatedAtDesc(String endpoint);
}
