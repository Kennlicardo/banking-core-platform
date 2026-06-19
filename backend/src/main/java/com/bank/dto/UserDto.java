package com.bank.dto;
import lombok.*;
import java.util.UUID;
@Data @Builder
public class UserDto {
    public UUID id;
    public String email;
    public String fullName;
    public String role;
}
