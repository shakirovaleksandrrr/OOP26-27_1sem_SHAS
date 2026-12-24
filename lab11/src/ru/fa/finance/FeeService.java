package ru.fa.finance;

import java.math.BigDecimal;

public record FeeService(FeeStrategy strategy) {
    public BigDecimal fee(Transaction transaction) {
        return strategy.calculate(transaction);
    }
}
