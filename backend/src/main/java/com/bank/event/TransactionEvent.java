package com.bank.event;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TransactionEvent {
    private String eventType; // TRANSACTION_COMPLETED | TRANSACTION_FAILED | FRAUD_ALERT
    private UUID transactionId;
    private String referenceNumber;
    private String fromAccount;
    private String toAccount;
    private BigDecimal amount;
    private String currency;
    private String status;
    private UUID userId;
    private String userEmail;
    private Instant occurredAt;
}
