package ru.fa.finance;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Transaction(LocalDate date, BigDecimal amount, String category) {
    public Transaction {
        if (date == null || amount == null || amount.signum() <= 0 || category == null || category.isBlank()) {
            throw new IllegalArgumentException("Проверьте дату, сумму и категорию");
        }
    }
}
