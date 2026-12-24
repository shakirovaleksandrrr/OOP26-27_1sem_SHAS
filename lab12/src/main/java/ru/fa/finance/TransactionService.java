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

    private BigDecimal spentOn(java.time.LocalDate date) {
        BigDecimal total = BigDecimal.ZERO;
        for (Transaction old : expenses()) {
            if (old.date().equals(date)) {
                total = total.add(old.amount());
            }
        }
        return total;
    }

    public void addExpense(Transaction expense) {
        BigDecimal total = spentOn(expense.date()).add(expense.amount());
        if (total.compareTo(dailyLimit) > 0) {
            throw new IllegalArgumentException("Превышен дневной лимит");
        }
        repository.save(expense);
    }
}
