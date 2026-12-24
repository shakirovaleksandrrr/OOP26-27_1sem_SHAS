package ru.fa.finance;

import java.util.ArrayList;
import java.util.List;

public class TransactionService {
    private final List<Transaction> expenses = new ArrayList<>();
    private final List<TransactionListener> listeners = new ArrayList<>();

    public void subscribe(TransactionListener listener) {
        listeners.add(listener);
    }

    public void add(Transaction operation) {
        expenses.add(operation);
        // Уведомляем подписчиков после добавления расхода.
        for (var listener : listeners) {
            listener.onTransactionCreated(operation);
        }
    }

    public List<Transaction> all() {
        return List.copyOf(expenses);
    }
}
