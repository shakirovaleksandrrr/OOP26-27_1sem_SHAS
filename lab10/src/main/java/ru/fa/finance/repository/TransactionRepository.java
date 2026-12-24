package ru.fa.finance.repository;

import java.util.*;
import ru.fa.finance.domain.TransactionEntity;

public interface TransactionRepository {
    TransactionEntity save(TransactionEntity operation);
    List<TransactionEntity> findAll();
    Optional<TransactionEntity> findById(UUID id);
    boolean delete(UUID id);
}
