package com.bank.dto;
import jakarta.validation.constraints.*;
import lombok.Data;
@Data
public class RegisterRequest {
    @Email @NotBlank public String email;
    @NotBlank @Size(min=8) public String password;
    @NotBlank public String fullName;
}
