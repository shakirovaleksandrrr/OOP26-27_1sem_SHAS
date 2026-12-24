package ru.fa.finance;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TransactionServiceTest {
    private final LocalDate today = LocalDate.of(2026, 9, 1);
    private final Transaction lunch = new Transaction(today, new BigDecimal("300"), "Обед");
    private final TransactionRepository repository = mock(TransactionRepository.class);
    private final TransactionService service = new TransactionService(repository, new BigDecimal("500"));

    @Test
    void readsExpensesFromRepository() {
        when(repository.findAll()).thenReturn(List.of(lunch));
        assertEquals(List.of(lunch), service.expenses());
        verify(repository).findAll();
    }

    @Test
    void rejectsExpenseOverDailyLimit() {
        when(repository.findAll()).thenReturn(List.of(lunch));
        var taxi = new Transaction(today, new BigDecimal("200.01"), "Такси");
        assertThrows(IllegalArgumentException.class, () -> service.addExpense(taxi));
        verify(repository, never()).save(any());
    }

    @Test
    void acceptsExactLimitAndIgnoresYesterday() {
        var yesterday = new Transaction(today.minusDays(1), new BigDecimal("500"), "Книги");
        when(repository.findAll()).thenReturn(List.of(yesterday, lunch));
        var taxi = new Transaction(today, new BigDecimal("200"), "Такси");
        service.addExpense(taxi);
        verify(repository).save(taxi);
    }
}
