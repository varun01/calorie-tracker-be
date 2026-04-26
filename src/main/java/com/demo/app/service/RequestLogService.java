package com.demo.app.service;

import com.demo.app.entity.RequestLog;
import com.demo.app.repository.RequestLogRepository;
import org.springframework.stereotype.Service;

@Service
public class RequestLogService {

    private final RequestLogRepository repository;

    public RequestLogService(RequestLogRepository repository) {
        this.repository = repository;
    }

    public void log(String endpoint, String requestBody, int responseStatus, long processingTimeMs) {
        RequestLog log = new RequestLog();
        log.setEndpoint(endpoint);
        log.setRequestBody(requestBody);
        log.setResponseStatus(responseStatus);
        log.setProcessingTimeMs(processingTimeMs);
        repository.save(log);
    }
}
