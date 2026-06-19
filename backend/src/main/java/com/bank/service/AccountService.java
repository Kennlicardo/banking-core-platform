package com.bank.service;

import com.bank.dto.AccountDto;
import com.bank.dto.CreateAccountRequest;
import com.bank.exception.BankingException;
import com.bank.model.Account;
import com.bank.model.Account.AccountStatus;
import com.bank.model.Account.AccountType;
import com.bank.model.User;
import com.bank.repository.AccountRepository;
import com.bank.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;

    @Transactional
    public AccountDto createAccount(UUID userId, CreateAccountRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> BankingException.notFound("User not found"));
        Account account = Account.builder()
                .accountNumber(generateAccountNumber())
                .user(user)
                .accountType(AccountType.valueOf(req.getAccountType().toUpperCase()))
                .currency(req.getCurrency())
                .status(AccountStatus.ACTIVE)
                .build();
        account = accountRepository.save(account);
        auditService.log(userId, "ACCOUNT_CREATED", "ACCOUNT", account.getId(), null,
                toMap(account), null, null);
        return toDto(account);
    }

    @Cacheable(value = "accounts", key = "#userId")
    @Transactional(readOnly = true)
    public List<AccountDto> getAccountsByUser(UUID userId) {
        return accountRepository.findByUserIdAndStatus(userId, AccountStatus.ACTIVE)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    @Cacheable(value = "accounts", key = "#accountNumber")
    @Transactional(readOnly = true)
    public AccountDto getAccount(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .map(this::toDto)
                .orElseThrow(() -> BankingException.notFound("Account not found: " + accountNumber));
    }

    @CacheEvict(value = "accounts", key = "#userId")
    @Transactional
    public AccountDto suspendAccount(UUID accountId, UUID userId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> BankingException.notFound("Account not found"));
        account.setStatus(AccountStatus.SUSPENDED);
        account = accountRepository.save(account);
        auditService.log(userId, "ACCOUNT_SUSPENDED", "ACCOUNT", accountId, null, null, null, null);
        return toDto(account);
    }

    private String generateAccountNumber() {
        String num;
        do {
            num = "ACC" + String.format("%010d", new Random().nextLong(9_000_000_000L) + 1_000_000_000L);
        } while (accountRepository.existsByAccountNumber(num));
        return num;
    }

    private AccountDto toDto(Account a) {
        return AccountDto.builder()
                .id(a.getId())
                .accountNumber(a.getAccountNumber())
                .accountType(a.getAccountType().name())
                .balance(a.getBalance())
                .currency(a.getCurrency())
                .status(a.getStatus().name())
                .createdAt(a.getCreatedAt())
                .ownerName(a.getUser().getFullName())
                .build();
    }

    private java.util.Map<String, Object> toMap(Account a) {
        return java.util.Map.of(
                "accountNumber", a.getAccountNumber(),
                "type", a.getAccountType().name(),
                "status", a.getStatus().name()
        );
    }
}
