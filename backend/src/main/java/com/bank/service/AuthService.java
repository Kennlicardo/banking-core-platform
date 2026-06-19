package com.bank.service;

import com.bank.dto.*;
import com.bank.exception.BankingException;
import com.bank.model.User;
import com.bank.repository.UserRepository;
import com.bank.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authManager;
    private final AuditService auditService;

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail()))
            throw BankingException.conflict("Email already registered");

        User user = User.builder()
                .email(req.getEmail())
                .password(passwordEncoder.encode(req.getPassword()))
                .fullName(req.getFullName())
                .role(User.Role.CUSTOMER)
                .build();
        user = userRepository.save(user);
        auditService.log(user.getId(), "USER_REGISTERED", "USER", user.getId(),
                null, Map.of("email", user.getEmail()), null, null);
        return buildAuthResponse(user);
    }

    public AuthResponse login(AuthRequest req) {
        try {
            authManager.authenticate(new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword()));
        } catch (AuthenticationException e) {
            throw BankingException.badRequest("Invalid credentials");
        }
        User user = userRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> BankingException.notFound("User not found"));
        auditService.log(user.getId(), "USER_LOGIN", "USER", user.getId(), null, null, null, null);
        return buildAuthResponse(user);
    }

    private AuthResponse buildAuthResponse(User user) {
        Map<String, Object> claims = Map.of("role", user.getRole().name(), "userId", user.getId().toString());
        String accessToken = jwtService.generateToken(user.getEmail(), claims);
        String refreshToken = jwtService.generateRefreshToken(user.getEmail());
        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtService.getExpiration())
                .user(UserDto.builder()
                        .id(user.getId()).email(user.getEmail())
                        .fullName(user.getFullName()).role(user.getRole().name())
                        .build())
                .build();
    }
}
