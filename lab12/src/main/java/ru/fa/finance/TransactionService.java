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
        BigDecimal total = expense.amount();
        for (Transaction old : expenses()) {
            if (old.date().equals(expense.date())) {
                total = total.add(old.amount());
            }
        }
        if (total.compareTo(dailyLimit) > 0) {
            throw new IllegalArgumentException("Превышен дневной лимит");
        }
        repository.save(expense);
    }
}
