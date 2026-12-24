package ru.fa.finance;

import java.util.List;
import java.util.StringJoiner;

interface ReportFormatter {
    String format(List<Transaction> operations);
}

public abstract class ReportGenerator {
    protected abstract ReportFormatter createFormatter();

    public final String generate(List<Transaction> operations) {
        return createFormatter().format(operations);
    }
}

class CsvReportGenerator extends ReportGenerator {
    protected ReportFormatter createFormatter() {
        return new CsvFormatter();
    }
}

class CsvFormatter implements ReportFormatter {
    public String format(List<Transaction> operations) {
        StringJoiner rows = new StringJoiner("\n");
        rows.add("Дата;Сумма;Категория");
        for (var t : operations) {
            String category = t.category().replace("\"", "\"\"");
            rows.add(t.date() + ";" + t.amount() + ";\"" + category + "\"");
        }
        return rows.toString();
    }
}

class TextReportGenerator extends ReportGenerator {
    protected ReportFormatter createFormatter() {
        return new TextFormatter();
    }
}

class TextFormatter implements ReportFormatter {
    public String format(List<Transaction> operations) {
        StringJoiner rows = new StringJoiner("\n");
        for (var t : operations) {
            rows.add(t.date() + " " + t.category() + " — " + t.amount() + " руб.");
        }
        return rows.toString();
    }
}
