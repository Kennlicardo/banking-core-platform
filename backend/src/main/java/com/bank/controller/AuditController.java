package com.bank.controller;
import com.bank.model.AuditLog;
import com.bank.repository.AuditLogRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController @RequestMapping("/api/v1/audit")
@RequiredArgsConstructor @Tag(name = "Audit") @SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
public class AuditController {
    private final AuditLogRepository auditLogRepository;

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get audit trail for user")
    public ResponseEntity<Page<AuditLog>> byUser(@PathVariable UUID userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        return ResponseEntity.ok(auditLogRepository.findByUserIdOrderByCreatedAtDesc(userId, PageRequest.of(page, size)));
    }

    @GetMapping("/entity/{type}/{id}")
    @Operation(summary = "Get audit trail for entity")
    public ResponseEntity<Page<AuditLog>> byEntity(@PathVariable String type, @PathVariable UUID id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        return ResponseEntity.ok(auditLogRepository.findByEntityTypeAndEntityIdOrderByCreatedAtDesc(type, id, PageRequest.of(page, size)));
    }
}
