# Лабораторная работа № 11. Паттерны проектирования и SOLID

## 1. Цель работы

Реализовать смену тарифов, уведомления о расходах и формирование отчётов в двух форматах. Определить, какие части приложения изменяются при добавлении нового варианта поведения.

## 2. Исходные данные

Для расчётов использованы две операции за 1 сентября 2026 года. Стоимость обеда составила 300 руб., билетов — 6 000 руб. Комиссии сравнивались на одной и той же покупке обеда.

## 3. Расчёт комиссии по тарифу

При выборе тарифа по строке каждый новый вариант потребовал бы дополнительного условия в методе расчёта. В работе применён паттерн «Стратегия». Формулы вынесены в классы, реализующие общий интерфейс FeeStrategy.

*Листинг 1. Расчёт стандартной и студенческой комиссий*

```java
public interface FeeStrategy {
    BigDecimal calculate(Transaction operation);
}

class StandardFeeStrategy implements FeeStrategy {
    public BigDecimal calculate(Transaction operation) {
        return operation.amount().multiply(new BigDecimal("0.02")).setScale(2, RoundingMode.HALF_UP);
    }
}

class StudentFeeStrategy implements FeeStrategy {
    public BigDecimal calculate(Transaction operation) {
        return operation.amount().multiply(new BigDecimal("0.01")).setScale(2, RoundingMode.HALF_UP);
    }
}
```

*Листинг 2. Передача стратегии в FeeService*

```java
public record FeeService(FeeStrategy strategy) {
    public BigDecimal fee(Transaction transaction) {
        return strategy.calculate(transaction);
    }
}
```

При вызове strategy.calculate выполняется метод переданного объекта. Для стандартного тарифа получено 300 × 0,02 = 6 руб., для студенческого — 300 × 0,01 = 3 руб. Премиальный тариф вернул ноль.

## 4. Обработка событий

Для регистрации нескольких реакций на покупку применён паттерн «Наблюдатель». TransactionService хранит список подписчиков с общим методом onTransactionCreated. В классе Main зарегистрированы три объекта.

*Листинг 3. Добавление операции и уведомление подписчиков*

```java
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
```

| Подписчик | Результат для двух покупок |
| --- | --- |
| AuditListener | В журнал выведены обе операции. |
| LargeExpenseAlertListener | Предупреждение выведено только для билетов. |
| StatisticsListener | Итог расходов составил 6 300 руб. |

Проверка порога выполняется через compareTo. Условие строго больше 5 000 исключает срабатывание при точном равенстве. Сумма обеда ниже границы, билеты превышают её на 1 000 руб.

Обработчики вызываются последовательно после добавления записи. В данной реализации исключение в одном обработчике может прервать вызов следующих подписчиков.

## 5. Формирование отчётов

В программе реализованы два представления одного списка расходов. Текстовый вариант предназначен для чтения в консоли. В CSV поля разделены точкой с запятой.

*Листинг 4. Фабричный метод в ReportGenerator*

```java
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
```

Метод generate определяет общую последовательность действий. Вызов createFormatter передаётся конкретному подклассу. Для CsvReportGenerator создаётся CsvFormatter, а для TextReportGenerator — TextFormatter. Выбор формата определяется реализацией переопределённого метода.

*Листинг 5. Представление одной покупки в CSV и в тексте*

```text
2026-09-01;300;"Обед"
2026-09-01 Обед — 300 руб.
```

При формировании CSV название категории заключается в кавычки. Кавычки внутри названия удваиваются. Это сохраняет границы столбцов, если в названии встречается разделитель.

## 6. Единый экземпляр настроек

*Листинг 6. Объявление Settings*

```java
enum Settings {
    INSTANCE;
    final String currency = "руб.";
}
```

Обозначение валюты хранится в Settings.INSTANCE. В пределах загрузчика классов определена одна константа перечисления. В Spring область singleton ограничена определением бина и контейнером. Для списка расходов использован отдельный экземпляр сервиса, чтобы разные запуски тестов не разделяли изменяемое состояние.

## 7. Анализ применения SOLID

Для анализа использованы классы тарифов и подписчиков из данной работы, а также две реализации хранилища из лабораторной работы №10.

| Принцип | Применение в проекте |
| --- | --- |
| SRP — одна ответственность | Transaction хранит данные операции. Формат вывода определяют отдельные классы. |
| OCP — расширяемость | Новый тариф реализует FeeStrategy. Расчёт в FeeService остаётся общим. |
| LSP — подстановка | В работе №10 одно и то же поведение API проверено с двумя реализациями TransactionRepository. |
| ISP — разделение интерфейсов | Подписчику требуется только метод onTransactionCreated. |
| DIP — инверсия зависимостей | FeeService принимает интерфейс стратегии. Сервис операций в №10 зависит от интерфейса хранилища. |

## 8. Результаты проверки

В Main проверены три значения комиссии, сумма покупок и фрагменты обоих отчётов. Проверки assert прошли. В консоли зафиксированы две записи аудита и одно уведомление о крупном расходе.

## 9. Вывод

Расчёт комиссии зависит от выбранного тарифа, обработка покупки — от состава подписчиков, представление отчёта — от подкласса генератора. Эти три решения можно изменять независимо. Для добавления тарифа потребуется новый класс и его регистрация в Main. Менять существующие формулы при этом не требуется.
