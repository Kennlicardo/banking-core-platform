package com.bank.repository;
import com.bank.model.Account;
import com.bank.model.Account.AccountStatus;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;
public interface AccountRepository extends JpaRepository<Account, UUID> {
    List<Account> findByUserIdAndStatus(UUID userId, AccountStatus status);
    Optional<Account> findByAccountNumber(String accountNumber);
    @Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Account a WHERE a.accountNumber = :num")
    Optional<Account> findByAccountNumberForUpdate(@Param("num") String accountNumber);
    boolean existsByAccountNumber(String accountNumber);
}
