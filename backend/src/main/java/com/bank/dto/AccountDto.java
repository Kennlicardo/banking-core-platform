package com.bank.dto;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
@Data @Builder
public class AccountDto {
    public UUID id;
    public String accountNumber;
    public String accountType;
    public BigDecimal balance;
    public String currency;
    public String status;
    public Instant createdAt;
    public String ownerName;
}
