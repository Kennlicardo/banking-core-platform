package com.bank.service;
import com.bank.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service @RequiredArgsConstructor @Slf4j
public class FraudDetectionService {
    private final TransactionRepository transactionRepository;

    @Value("${app.fraud.max-daily-transfer}") private BigDecimal maxDailyTransfer;
    @Value("${app.fraud.single-tx-threshold}") private BigDecimal singleTxThreshold;

    public FraudResult evaluate(UUID fromAccountId, BigDecimal amount) {
        // Rule 1: Single tx threshold
        if (amount.compareTo(singleTxThreshold) > 0) {
            return FraudResult.flagged("Amount exceeds single transaction threshold");
        }
        // Rule 2: Daily limit
        Instant startOfDay = Instant.now().truncatedTo(ChronoUnit.DAYS);
        BigDecimal dailyTotal = transactionRepository.sumTransfersSince(fromAccountId, startOfDay);
        if (dailyTotal.add(amount).compareTo(maxDailyTransfer) > 0) {
            return FraudResult.flagged("Daily transfer limit exceeded");
        }
        // Rule 3: Velocity check (> 10 tx in last hour = suspicious)
        long recentCount = transactionRepository.countTransactionsSince(
            fromAccountId, Instant.now().minus(1, ChronoUnit.HOURS));
        if (recentCount >= 10) {
            return FraudResult.flagged("High transaction velocity detected");
        }
        return FraudResult.clean();
    }

    public record FraudResult(boolean flagged, String reason) {
        static FraudResult flagged(String r) { return new FraudResult(true, r); }
        static FraudResult clean() { return new FraudResult(false, null); }
    }
}
