package ru.fa.finance;

import java.lang.reflect.*;
import java.time.LocalDate;
import java.util.List;

public class Main {
    public record Transaction(@ReportColumn(name = "Сумма", order = 2) int amount,
                              @ReportColumn(name = "Дата", order = 1) LocalDate date) {}

    public record Wallet(@ReportColumn(name = "Кошелёк", order = 1) String name,
                         @ReportColumn(name = "Баланс", order = 2) int balance,
                         int id) {}

    static void inspect(Object object) {
        Class<?> type = object.getClass();
        System.out.println(type.getName());
        for (Method m : type.getDeclaredMethods()) {
            System.out.printf("%s %s %s, ReportColumn: %b%n", Modifier.toString(m.getModifiers()),
                    m.getReturnType().getSimpleName(), m.getName(), m.isAnnotationPresent(ReportColumn.class));
        }
    }

    public static void main(String[] args) throws ReflectiveOperationException {
        var transaction = new Transaction(300, LocalDate.of(2026, 9, 1));
        var wallet = new Wallet("Карта", 1200, 7);
        inspect(transaction);
        inspect(wallet);
        var exporter = new AnnotationReportExporter();
        String operations = exporter.export(List.of(transaction));
        String wallets = exporter.export(List.of(wallet));
        System.out.println(operations);
        System.out.println(wallets);
        assert operations.equals("Дата | Сумма\n2026-09-01 | 300");
        assert wallets.equals("Кошелёк | Баланс\nКарта | 1200");
        assert exporter.export(List.of()).isEmpty();
    }
}
