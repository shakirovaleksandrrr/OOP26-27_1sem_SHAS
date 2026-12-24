package ru.fa.finance;

import java.math.BigDecimal;

public interface TransactionListener {
    void onTransactionCreated(Transaction operation);
}

class AuditListener implements TransactionListener {
    public void onTransactionCreated(Transaction operation) {
        System.out.println("Добавлена операция: " + operation);
    }
}

class LargeExpenseAlertListener implements TransactionListener {
    public void onTransactionCreated(Transaction operation) {
        if (operation.amount().compareTo(new BigDecimal("5000")) > 0) {
            System.out.println("Крупный расход: " + operation.amount());
        }
    }
}

class StatisticsListener implements TransactionListener {
    private BigDecimal total = BigDecimal.ZERO;

    public void onTransactionCreated(Transaction operation) {
        total = total.add(operation.amount());
    }

    public BigDecimal total() { return total; }
}
