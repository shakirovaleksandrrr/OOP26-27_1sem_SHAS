package ru.fa.finance;

import java.math.BigDecimal;
import java.math.RoundingMode;

public interface FeeStrategy {
    BigDecimal calculate(Transaction operation);
}

class StandardFeeStrategy implements FeeStrategy {
    public BigDecimal calculate(Transaction operation) {
        return operation.amount().multiply(new BigDecimal("0.02")).setScale(2, RoundingMode.HALF_UP);
    }
}

class StudentFeeStrategy implements FeeStrategy {
    public BigDecimal calculate(Transaction operation) {
        return operation.amount().multiply(new BigDecimal("0.01")).setScale(2, RoundingMode.HALF_UP);
    }
}

class PremiumFeeStrategy implements FeeStrategy {
    public BigDecimal calculate(Transaction operation) {
        return BigDecimal.ZERO;
    }
}
