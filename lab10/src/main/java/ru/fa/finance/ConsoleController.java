package ru.fa.finance;

import java.math.BigDecimal;
import java.time.LocalDate;
import ru.fa.finance.dto.NewTransaction;
import ru.fa.finance.repository.InMemoryTransactionRepository;
import ru.fa.finance.service.TransactionService;

// Здесь зависимости связываются вручную, без запуска Spring.
public record ConsoleController(TransactionService service) {
    public void showReport() {
        System.out.println(service.summary());
    }

    public static void main(String[] args) {
        var repository = new InMemoryTransactionRepository();
        var service = new TransactionService(repository);
        var controller = new ConsoleController(service);
        service.create(new NewTransaction(LocalDate.now(), NewTransaction.Type.EXPENSE,
                new BigDecimal("300"), "Еда", "Обед"));
        controller.showReport();
    }
}
