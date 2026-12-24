package ru.fa.finance.service;

import java.math.BigDecimal;
import java.util.*;
import org.springframework.stereotype.Service;
import ru.fa.finance.domain.TransactionEntity;
import ru.fa.finance.dto.NewTransaction;
import ru.fa.finance.repository.TransactionRepository;

@Service
public class TransactionService {
    private final TransactionRepository repository;

    public TransactionService(TransactionRepository repository) {
        this.repository = repository;
    }

    public TransactionEntity create(NewTransaction input) {
        return repository.save(new TransactionEntity(input));
    }

    public List<TransactionEntity> all() { return repository.findAll(); }
    public Optional<TransactionEntity> find(UUID id) { return repository.findById(id); }
    public boolean delete(UUID id) { return repository.delete(id); }

    public Map<String, BigDecimal> summary() {
        BigDecimal income = BigDecimal.ZERO;
        BigDecimal expenses = BigDecimal.ZERO;
        for (var operation : all()) {
            if (operation.getType() == NewTransaction.Type.INCOME) {
                income = income.add(operation.getAmount());
            } else {
                expenses = expenses.add(operation.getAmount());
            }
        }
        return Map.of("income", income, "expenses", expenses, "balance", income.subtract(expenses));
    }

    public Map<String, BigDecimal> byCategory() {
        var totals = new TreeMap<String, BigDecimal>();
        // Доходы не должны попадать в отчёт о расходах.
        for (var operation : all()) {
            if (operation.getType() == NewTransaction.Type.EXPENSE) {
                totals.merge(operation.getCategory(), operation.getAmount(), BigDecimal::add);
            }
        }
        return totals;
    }
}
