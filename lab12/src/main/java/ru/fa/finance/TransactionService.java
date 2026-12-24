package ru.fa.finance;

import java.math.BigDecimal;
import java.util.List;

public class TransactionService {
    private final TransactionRepository repository;
    private final BigDecimal dailyLimit;

    public TransactionService(TransactionRepository repository, BigDecimal dailyLimit) {
        this.repository = repository;
        this.dailyLimit = dailyLimit;
    }

    public List<Transaction> expenses() {
        return repository.findAll();
    }

    public void addExpense(Transaction expense) {
        repository.save(expense);
    }
}
