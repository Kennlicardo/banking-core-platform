package com.bank.service;

import com.bank.dto.PagedResponse;
import com.bank.dto.TransactionDto;
import com.bank.dto.TransferRequest;
import com.bank.event.NotificationEvent;
import com.bank.event.TransactionEvent;
import com.bank.exception.BankingException;
import com.bank.model.Account;
import com.bank.model.Transaction;
import com.bank.model.Transaction.TransactionStatus;
import com.bank.model.Transaction.TransactionType;
import com.bank.repository.AccountRepository;
import com.bank.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final FraudDetectionService fraudService;
    private final KafkaEventPublisher eventPublisher;
    private final AuditService auditService;

    /**
     * Idempotent fund transfer with pessimistic locking + fraud check.
     * Uses distributed transaction pattern: DB commit → Kafka event.
     */
    @Transactional
    public TransactionDto transfer(TransferRequest req, UUID initiatorUserId) {
        // Idempotency check
        if (req.getIdempotencyKey() != null) {
            return transactionRepository.findByIdempotencyKey(req.getIdempotencyKey())
                    .map(this::toDto).orElseGet(() -> executeTransfer(req, initiatorUserId));
        }
        return executeTransfer(req, initiatorUserId);
    }

    private TransactionDto executeTransfer(TransferRequest req, UUID initiatorUserId) {
        // Acquire pessimistic locks in consistent order (prevent deadlocks)
        String first = req.getFromAccountNumber().compareTo(req.getToAccountNumber()) < 0
                ? req.getFromAccountNumber() : req.getToAccountNumber();
        String second = first.equals(req.getFromAccountNumber())
                ? req.getToAccountNumber() : req.getFromAccountNumber();

        Account a1 = accountRepository.findByAccountNumberForUpdate(first)
                .orElseThrow(() -> BankingException.notFound("Account not found: " + first));
        Account a2 = accountRepository.findByAccountNumberForUpdate(second)
                .orElseThrow(() -> BankingException.notFound("Account not found: " + second));

        Account fromAccount = a1.getAccountNumber().equals(req.getFromAccountNumber()) ? a1 : a2;
        Account toAccount   = a1.getAccountNumber().equals(req.getToAccountNumber()) ? a1 : a2;

        // Validations
        if (fromAccount.getStatus() != Account.AccountStatus.ACTIVE)
            throw BankingException.badRequest("Source account is not active");
        if (toAccount.getStatus() != Account.AccountStatus.ACTIVE)
            throw BankingException.badRequest("Destination account is not active");
        if (fromAccount.getBalance().compareTo(req.getAmount()) < 0)
            throw BankingException.badRequest("Insufficient funds");

        // Fraud detection
        FraudDetectionService.FraudResult fraud = fraudService.evaluate(fromAccount.getId(), req.getAmount());

        Transaction.TransactionStatus finalStatus = fraud.flagged()
                ? TransactionStatus.FLAGGED : TransactionStatus.COMPLETED;

        // Debit / Credit (skip if flagged)
        if (!fraud.flagged()) {
            fromAccount.setBalance(fromAccount.getBalance().subtract(req.getAmount()));
            toAccount.setBalance(toAccount.getBalance().add(req.getAmount()));
            accountRepository.save(fromAccount);
            accountRepository.save(toAccount);
        }

        Transaction tx = Transaction.builder()
                .referenceNumber(generateRef())
                .fromAccount(fromAccount)
                .toAccount(toAccount)
                .amount(req.getAmount())
                .currency(fromAccount.getCurrency())
                .type(TransactionType.TRANSFER)
                .status(finalStatus)
                .description(req.getDescription())
                .idempotencyKey(req.getIdempotencyKey())
                .processedAt(fraud.flagged() ? null : Instant.now())
                .build();
        tx = transactionRepository.save(tx);

        // Async audit log
        auditService.log(initiatorUserId, "FUND_TRANSFER", "TRANSACTION", tx.getId(),
                null, java.util.Map.of("ref", tx.getReferenceNumber(),
                        "amount", tx.getAmount(), "status", finalStatus), null, null);

        // Publish Kafka events (outbox pattern in prod would use Debezium)
        TransactionEvent event = TransactionEvent.builder()
                .eventType(fraud.flagged() ? "FRAUD_ALERT" : "TRANSACTION_COMPLETED")
                .transactionId(tx.getId())
                .referenceNumber(tx.getReferenceNumber())
                .fromAccount(fromAccount.getAccountNumber())
                .toAccount(toAccount.getAccountNumber())
                .amount(tx.getAmount())
                .currency(tx.getCurrency())
                .status(finalStatus.name())
                .userId(initiatorUserId)
                .occurredAt(Instant.now())
                .build();

        if (fraud.flagged()) {
            log.warn("Fraud detected for tx {}: {}", tx.getReferenceNumber(), fraud.reason());
            eventPublisher.publishFraudAlert(event);
        } else {
            eventPublisher.publishTransaction(event);
            eventPublisher.publishNotification(NotificationEvent.builder()
                    .userId(initiatorUserId)
                    .channel("EMAIL")
                    .template("TRANSFER_SUCCESS")
                    .subject("Transfer Confirmed")
                    .message(String.format("Transfer of %s %s to %s is complete. Ref: %s",
                            tx.getAmount(), tx.getCurrency(),
                            toAccount.getAccountNumber(), tx.getReferenceNumber()))
                    .build());
        }
        return toDto(tx);
    }

    @Cacheable(value = "transactions", key = "#accountId + '-' + #page + '-' + #size")
    @Transactional(readOnly = true)
    public PagedResponse<TransactionDto> getTransactionHistory(UUID accountId, int page, int size) {
        Page<Transaction> txPage = transactionRepository
                .findByFromAccountIdOrToAccountIdOrderByCreatedAtDesc(
                        accountId, accountId, PageRequest.of(page, size));
        return PagedResponse.<TransactionDto>builder()
                .content(txPage.getContent().stream().map(this::toDto).toList())
                .page(page).size(size)
                .totalElements(txPage.getTotalElements())
                .totalPages(txPage.getTotalPages())
                .build();
    }

    private String generateRef() {
        return "TXN" + System.currentTimeMillis() + UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
    }

    private TransactionDto toDto(Transaction t) {
        return TransactionDto.builder()
                .id(t.getId())
                .referenceNumber(t.getReferenceNumber())
                .fromAccount(t.getFromAccount() != null ? t.getFromAccount().getAccountNumber() : null)
                .toAccount(t.getToAccount() != null ? t.getToAccount().getAccountNumber() : null)
                .amount(t.getAmount())
                .currency(t.getCurrency())
                .type(t.getType().name())
                .status(t.getStatus().name())
                .description(t.getDescription())
                .createdAt(t.getCreatedAt())
                .processedAt(t.getProcessedAt())
                .build();
    }
}
