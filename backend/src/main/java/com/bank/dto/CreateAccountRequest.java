package com.bank.dto;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
@Data
public class CreateAccountRequest {
    @NotBlank public String accountType;
    public String currency = "USD";
}
