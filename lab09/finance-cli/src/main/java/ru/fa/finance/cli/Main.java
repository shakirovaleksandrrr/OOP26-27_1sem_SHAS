package ru.fa.finance.cli;

import ru.fa.finance.model.Transaction;
import ru.fa.finance.service.FeeService;
import ru.fa.finance.reflect.Inspector;

public class Main {
    public static void main(String[] args) throws ReflectiveOperationException {
        var operation = new Transaction(1500);
        System.out.println("Комиссия: " + FeeService.calculate(operation));
        Inspector.inspect(operation);
    }
}
