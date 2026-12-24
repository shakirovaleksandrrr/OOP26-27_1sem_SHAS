package ru.fa.finance.service;

import ru.fa.finance.internal.InternalCalculator;
import ru.fa.finance.model.Transaction;

public class FeeService {
    public static int calculate(Transaction operation) {
        return InternalCalculator.fee(operation.amount());
    }
}
