package com.bank.service;
import com.bank.model.AuditLog;
import com.bank.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.UUID;

@Service @RequiredArgsConstructor
public class AuditService {
    private final AuditLogRepository repo;

    @Async
    public void log(UUID userId, String action, String entityType, UUID entityId,
                    Map<String, Object> oldVal, Map<String, Object> newVal,
                    String ip, String userAgent) {
        repo.save(AuditLog.builder()
            .userId(userId).action(action).entityType(entityType).entityId(entityId)
            .oldValue(oldVal).newValue(newVal).ipAddress(ip).userAgent(userAgent)
            .build());
    }
}
