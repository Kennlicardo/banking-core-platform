package com.bank.controller;
import com.bank.dto.*;
import com.bank.repository.UserRepository;
import com.bank.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController @RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor @Tag(name = "Transactions") @SecurityRequirement(name = "bearerAuth")
public class TransactionController {
    private final TransactionService transactionService;
    private final UserRepository userRepository;

    @PostMapping("/transfer")
    @Operation(summary = "Initiate fund transfer")
    public ResponseEntity<TransactionDto> transfer(@Valid @RequestBody TransferRequest req,
                                                   @AuthenticationPrincipal UserDetails ud) {
        UUID userId = resolveUserId(ud);
        return ResponseEntity.ok(transactionService.transfer(req, userId));
    }

    @GetMapping("/account/{accountId}")
    @Operation(summary = "Get transaction history for account")
    public ResponseEntity<PagedResponse<TransactionDto>> history(
            @PathVariable UUID accountId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(transactionService.getTransactionHistory(accountId, page, size));
    }

    private UUID resolveUserId(UserDetails ud) {
        return userRepository.findByEmail(ud.getUsername())
                .orElseThrow(() -> com.bank.exception.BankingException.notFound("User not found"))
                .getId();
    }
}
