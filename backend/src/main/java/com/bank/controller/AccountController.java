package com.bank.controller;
import com.bank.dto.*;
import com.bank.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import com.bank.repository.UserRepository;
import java.util.List;
import java.util.UUID;

@RestController @RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor @Tag(name = "Accounts") @SecurityRequirement(name = "bearerAuth")
public class AccountController {
    private final AccountService accountService;
    private final UserRepository userRepository;

    @PostMapping
    @Operation(summary = "Open a new account")
    public ResponseEntity<AccountDto> create(@Valid @RequestBody CreateAccountRequest req,
                                             @AuthenticationPrincipal UserDetails ud) {
        UUID userId = resolveUserId(ud);
        return ResponseEntity.status(HttpStatus.CREATED).body(accountService.createAccount(userId, req));
    }

    @GetMapping
    @Operation(summary = "Get my accounts")
    public ResponseEntity<List<AccountDto>> myAccounts(@AuthenticationPrincipal UserDetails ud) {
        return ResponseEntity.ok(accountService.getAccountsByUser(resolveUserId(ud)));
    }

    @GetMapping("/{accountNumber}")
    @Operation(summary = "Get account details")
    public ResponseEntity<AccountDto> get(@PathVariable String accountNumber) {
        return ResponseEntity.ok(accountService.getAccount(accountNumber));
    }

    @PutMapping("/{accountId}/suspend")
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @Operation(summary = "Suspend an account (Manager+)")
    public ResponseEntity<AccountDto> suspend(@PathVariable UUID accountId,
                                              @AuthenticationPrincipal UserDetails ud) {
        return ResponseEntity.ok(accountService.suspendAccount(accountId, resolveUserId(ud)));
    }

    private UUID resolveUserId(UserDetails ud) {
        return userRepository.findByEmail(ud.getUsername())
                .orElseThrow(() -> com.bank.exception.BankingException.notFound("User not found"))
                .getId();
    }
}
