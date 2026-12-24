package ru.fa.finance;

import java.math.BigDecimal;
import java.time.LocalDate;

enum Settings {
    INSTANCE;
    final String currency = "руб.";
}

public class Main {
    public static void main(String[] args) {
        var service = new TransactionService();
        var stats = new StatisticsListener();
        service.subscribe(new AuditListener());
        service.subscribe(new LargeExpenseAlertListener());
        service.subscribe(stats);
        var day = LocalDate.of(2026, 9, 1);
        var lunch = new Transaction(day, new BigDecimal("300"), "Обед");
        service.add(lunch);
        service.add(new Transaction(day, new BigDecimal("6000"), "Билеты"));
        System.out.println("Итого: " + stats.total() + " " + Settings.INSTANCE.currency);
        assert stats.total().equals(new BigDecimal("6300"));

        FeeStrategy[] tariffs = {new StandardFeeStrategy(), new StudentFeeStrategy(), new PremiumFeeStrategy()};
        String[] expected = {"6.00", "3.00", "0"};
        for (int i = 0; i < tariffs.length; i++) {
            var fee = new FeeService(tariffs[i]).fee(lunch);
            System.out.println(tariffs[i].getClass().getSimpleName() + ": " + fee);
            assert fee.equals(new BigDecimal(expected[i]));
        }

        String csv = new CsvReportGenerator().generate(service.all());
        String text = new TextReportGenerator().generate(service.all());
        System.out.println(csv);
        System.out.println(text);
        assert csv.contains("300;\"Обед\"");
        assert text.contains("Билеты — 6000");
    }
}
