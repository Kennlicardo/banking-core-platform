package com.bank.dto;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
@Data @Builder
public class TransactionDto {
    public UUID id;
    public String referenceNumber;
    public String fromAccount;
    public String toAccount;
    public BigDecimal amount;
    public String currency;
    public String type;
    public String status;
    public String description;
    public Instant createdAt;
    public Instant processedAt;
}
