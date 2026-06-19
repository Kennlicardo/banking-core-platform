package com.bank.dto;
import lombok.*;
@Data @Builder
public class AuthResponse {
    public String accessToken;
    public String refreshToken;
    public String tokenType;
    public long expiresIn;
    public UserDto user;
}
