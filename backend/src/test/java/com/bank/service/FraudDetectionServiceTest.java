package com.bank.service;
import com.bank.repository.TransactionRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FraudDetectionServiceTest {
    @Mock TransactionRepository transactionRepository;
    @InjectMocks FraudDetectionService fraudService;

    @BeforeEach
    void setup() {
        ReflectionTestUtils.setField(fraudService, "maxDailyTransfer", new BigDecimal("100000"));
        ReflectionTestUtils.setField(fraudService, "singleTxThreshold", new BigDecimal("50000"));
    }

    @Test @DisplayName("Should flag transaction exceeding single-tx threshold")
    void shouldFlagLargeTransaction() {
        var result = fraudService.evaluate(UUID.randomUUID(), new BigDecimal("60000"));
        assertThat(result.flagged()).isTrue();
        assertThat(result.reason()).contains("threshold");
    }

    @Test @DisplayName("Should flag when daily limit exceeded")
    void shouldFlagDailyLimitExceeded() {
        UUID acct = UUID.randomUUID();
        when(transactionRepository.sumTransfersSince(eq(acct), any(Instant.class)))
            .thenReturn(new BigDecimal("90000"));
        var result = fraudService.evaluate(acct, new BigDecimal("20000"));
        assertThat(result.flagged()).isTrue();
        assertThat(result.reason()).contains("Daily");
    }

    @Test @DisplayName("Should flag high velocity transactions")
    void shouldFlagVelocity() {
        UUID acct = UUID.randomUUID();
        when(transactionRepository.sumTransfersSince(any(), any())).thenReturn(BigDecimal.ZERO);
        when(transactionRepository.countTransactionsSince(eq(acct), any(Instant.class))).thenReturn(15L);
        var result = fraudService.evaluate(acct, new BigDecimal("100"));
        assertThat(result.flagged()).isTrue();
        assertThat(result.reason()).contains("velocity");
    }

    @Test @DisplayName("Should pass clean transaction")
    void shouldPassCleanTransaction() {
        UUID acct = UUID.randomUUID();
        when(transactionRepository.sumTransfersSince(any(), any())).thenReturn(BigDecimal.ZERO);
        when(transactionRepository.countTransactionsSince(any(), any())).thenReturn(2L);
        var result = fraudService.evaluate(acct, new BigDecimal("1000"));
        assertThat(result.flagged()).isFalse();
    }
}
