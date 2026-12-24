package ru.fa.finance.repository.jpa;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.fa.finance.domain.TransactionEntity;

public interface TransactionJpaRepository extends JpaRepository<TransactionEntity, UUID> {
    long deleteTransactionById(UUID id);
}
