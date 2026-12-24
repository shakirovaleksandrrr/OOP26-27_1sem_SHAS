package ru.fa.finance.repository.jpa;

import java.util.*;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import ru.fa.finance.domain.TransactionEntity;
import ru.fa.finance.repository.TransactionRepository;

@Repository
@Profile("!memory")
public class H2Repository implements TransactionRepository {
    private final TransactionJpaRepository database;

    public H2Repository(TransactionJpaRepository database) {
        this.database = database;
    }

    public TransactionEntity save(TransactionEntity operation) {
        return database.save(operation);
    }

    public List<TransactionEntity> findAll() {
        return database.findAll();
    }

    public Optional<TransactionEntity> findById(UUID id) {
        return database.findById(id);
    }

    @Transactional
    public boolean delete(UUID id) {
        return database.deleteTransactionById(id) > 0;
    }
}
