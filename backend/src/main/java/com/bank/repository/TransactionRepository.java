package com.bank.repository;
import com.bank.model.Transaction;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
    Page<Transaction> findByFromAccountIdOrToAccountIdOrderByCreatedAtDesc(
        UUID fromId, UUID toId, Pageable pageable);
    Optional<Transaction> findByIdempotencyKey(String key);
    Optional<Transaction> findByReferenceNumber(String ref);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t " +
           "WHERE t.fromAccount.id = :accountId AND t.type = 'TRANSFER' " +
           "AND t.status = 'COMPLETED' AND t.createdAt >= :since")
    BigDecimal sumTransfersSince(@Param("accountId") UUID accountId, @Param("since") Instant since);

    @Query("SELECT COUNT(t) FROM Transaction t " +
           "WHERE t.fromAccount.id = :accountId AND t.createdAt >= :since")
    long countTransactionsSince(@Param("accountId") UUID accountId, @Param("since") Instant since);
}
