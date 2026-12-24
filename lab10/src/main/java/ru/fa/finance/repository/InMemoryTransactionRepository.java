package ru.fa.finance.repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import ru.fa.finance.domain.TransactionEntity;

@Repository
@Profile("memory")
public class InMemoryTransactionRepository implements TransactionRepository {
    private final Map<UUID, TransactionEntity> operations = new ConcurrentHashMap<>();

    public TransactionEntity save(TransactionEntity operation) {
        operations.put(operation.getId(), operation);
        return operation;
    }

    public List<TransactionEntity> findAll() {
        return List.copyOf(operations.values());
    }

    public Optional<TransactionEntity> findById(UUID id) {
        return Optional.ofNullable(operations.get(id));
    }

    public boolean delete(UUID id) {
        return operations.remove(id) != null;
    }
}
