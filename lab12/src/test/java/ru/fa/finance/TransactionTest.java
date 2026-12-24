package ru.fa.finance;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class TransactionTest {
    private Transaction expense(String amount) {
        return new Transaction(LocalDate.of(2026, 9, 1), new BigDecimal(amount), "Еда");
    }

    @ParameterizedTest
    @CsvSource({"0,false", "-1,false", "0.01,true", "1000,true"})
    void checksAmount(String amount, boolean valid) {
        if (valid) assertDoesNotThrow(() -> expense(amount));
        else assertThrows(IllegalArgumentException.class, () -> expense(amount));
    }

    @Test
    void equalTransactionsHaveSameHash() {
        var first = expense("10");
        var second = expense("10");
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(first, expense("20"));
    }

    @Test
    void sortsByAmount() {
        var list = new ArrayList<>(List.of(expense("10"), expense("2"), expense("5")));
        list.sort(Comparator.comparing(Transaction::amount));
        assertEquals(List.of(expense("2"), expense("5"), expense("10")), list);
    }

    @Test
    void feesDependOnTariff() {
        var operation = expense("100");
        assertEquals(new BigDecimal("2.00"), new StandardFeeStrategy().calculate(operation));
        assertEquals(new BigDecimal("1.00"), new StudentFeeStrategy().calculate(operation));
        assertEquals(BigDecimal.ZERO, new PremiumFeeStrategy().calculate(operation));
    }
}
