package com.bank.dto;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
@Data
public class TransferRequest {
    @NotBlank public String fromAccountNumber;
    @NotBlank public String toAccountNumber;
    @NotNull @DecimalMin("0.01") public BigDecimal amount;
    public String description;
    public String idempotencyKey;
}
