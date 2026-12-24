package ru.fa.finance.reflect;

import ru.fa.finance.model.Transaction;

public class Inspector {
    public static void inspect(Transaction operation) throws ReflectiveOperationException {
        var field = Transaction.class.getDeclaredField("amount");
        // Сначала проверяем, разрешён ли доступ из нашего модуля.
        if (field.trySetAccessible()) {
            System.out.println("Открыто поле amount: " + field.get(operation));
        } else {
            System.out.println("Поле amount закрыто");
        }
    }
}
