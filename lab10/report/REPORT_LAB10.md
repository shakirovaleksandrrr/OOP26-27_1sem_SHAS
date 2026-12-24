# Лабораторная работа № 10. Разработка REST-сервиса на Spring Boot

## 1. Цель работы

Разработать сервис для регистрации финансовых операций и расчёта итогов. Проверить, можно ли заменить способ хранения данных без изменения контроллера.

## 2. Структура приложения

В консольном варианте ConsoleController.main создаёт хранилище, передаёт его в TransactionService и связывает сервис с контроллером. В серверном варианте точкой входа служит FinanceApplication. Объекты приложения создаёт контейнер Spring.

*Листинг 1. Внедрение зависимости в TransactionService*

```java
@Service
public class TransactionService {
    private final TransactionRepository repository;

    public TransactionService(TransactionRepository repository) {
        this.repository = repository;
    }
```

Сервис получает через конструктор объект типа TransactionRepository. Выбор конкретной реализации вынесен из класса. Такой способ передачи зависимостей называется внедрением через конструктор. При единственном конструкторе Spring определяет его автоматически.

@Repository отмечает хранилище, @Service — класс расчётов, @RestController принимает HTTP-запросы и возвращает JSON. Если конструктор один, Spring выбирает его автоматически. В тесте @Autowired используется для получения TestRestTemplate.

В работе применены аннотации Jakarta Persistence для описания сущности и Jakarta Validation для проверки входных данных. Настройку сервера и связывание компонентов выполняет Spring Boot.

## 3. Обработка запросов

Клиент передаёт сведения об операции в формате JSON. Контроллер принимает запрос, сервис выполняет расчёты и обращается к репозиторию. Результат возвращается клиенту в теле HTTP-ответа.

## 4. Регистрация операции

В качестве контрольного примера использован расход на обед за 300 руб. Запрос отправляется методом POST по адресу /api/transactions.

*Листинг 2. Тело запроса*

```text
{
  "date": "2026-09-01", "type": "EXPENSE",
  "amount": 300, "category": "Еда", "description": "Обед"
}
```

*Листинг 3. Объект входных данных NewTransaction*

```java
public record NewTransaction(@NotNull LocalDate date, @NotNull Type type,
                             @NotNull @Positive @Digits(integer = 12, fraction = 2) BigDecimal amount,
                             @NotBlank @Size(max = 100) String category,
                             @Size(max = 255) String description) {
    public enum Type { INCOME, EXPENSE }
}
```

DTO — объект для передачи данных. @RequestBody связывает поля JSON с NewTransaction. Аннотация @Valid в контроллере включает проверку. @Positive требует сумму больше нуля, @Digits ограничивает количество цифр, @NotBlank отклоняет пустую категорию. Для amount = 0 клиент получит код 400.

*Листинг 4. Метод создания записи в контроллере*

```java
@PostMapping("/transactions")
@ResponseStatus(HttpStatus.CREATED)
public TransactionEntity create(@Valid @RequestBody NewTransaction input) {
    return service.create(input);
}
```

При корректном запросе сервис создаёт TransactionEntity. В её конструкторе UUID.randomUUID() генерирует идентификатор. Клиенту не нужно придумывать его заранее. После сохранения ответ содержит созданную запись и статус 201. Поле id из ответа понадобится для чтения и удаления.

## 5. Хранение данных

Интерфейс TransactionRepository задаёт операции save, findAll, findById и delete. Результат поиска оформлен как Optional. Отсутствие значения позволяет контроллеру вернуть код 404 для неизвестного идентификатора.

В основном режиме H2Repository передаёт операции в TransactionJpaRepository. В профиле memory данные хранятся в ConcurrentHashMap с ключом UUID. В обоих вариантах данные существуют до завершения процесса.

## 6. Расчёт финансовых показателей

Метод summary отдельно накапливает доходы и расходы, затем вычитает расходы из доходов. Метод byCategory учитывает только покупки. В обоих случаях список операций загружается через общий интерфейс хранилища.

*Листинг 5. Методы TransactionService*

```java
public Map<String, BigDecimal> summary() {
    BigDecimal income = BigDecimal.ZERO;
    BigDecimal expenses = BigDecimal.ZERO;
    for (var operation : all()) {
        if (operation.getType() == NewTransaction.Type.INCOME) {
            income = income.add(operation.getAmount());
        } else {
            expenses = expenses.add(operation.getAmount());
        }
    }
    return Map.of("income", income, "expenses", expenses, "balance", income.subtract(expenses));
}

public Map<String, BigDecimal> byCategory() {
    var totals = new TreeMap<String, BigDecimal>();
    // Доходы не должны попадать в отчёт о расходах.
    for (var operation : all()) {
        if (operation.getType() == NewTransaction.Type.EXPENSE) {
            totals.merge(operation.getCategory(), operation.getAmount(), BigDecimal::add);
        }
    }
    return totals;
}
```

## 7. Контрольный расчёт

Для двух покупок на 300 и 150 руб. в категории «Еда» и дохода 1 000 руб. ожидаемая сумма расходов составляет 450 руб., а баланс — 550 руб. При повторном названии категории merge передаёт предыдущую и новую суммы в BigDecimal::add. Поэтому в разбивке расходов обе покупки образуют одну строку.

## 8. Результаты интеграционного тестирования

Для проверки использованы ApiTest и его наследник MemoryApiTest. Каждый тест запускал встроенный сервер на свободном порту. В запросе передавалась одна операция типа EXPENSE на сумму 300 с категорией Food. Идентификатор для последующих запросов получен из ответа сервера.

| Запрос | Проверяемый результат |
| --- | --- |
| POST /api/transactions | Код 201, в ответе получен id. |
| GET /api/transactions | В списке одна операция. |
| GET /api/transactions/{id} | Категория Food. |
| GET /api/reports/summary | Баланс равен −300. |
| GET /api/reports/by-category | Сумма по Food равна 300. |
| DELETE и повторный GET | После удаления поиск вернул 404. |
| POST с пустым объектом | Получен код 400. |

## 9. Смена реализации репозитория

В основном тесте использована H2. Для MemoryApiTest задана аннотация @ActiveProfiles("memory"). При этом Spring выбрал InMemoryTransactionRepository. В сервисе и контроллере изменения не потребовались.

*Листинг 6. Команда запуска с профилем memory*

```text
run.bat --spring.profiles.active=memory
```

## 10. Вывод

Оба интеграционных теста прошли. На одинаковых запросах две реализации хранилища дали одинаковые результаты. Проверки отдельно подтвердили обработку двух ошибок — отсутствия записи и некорректных входных данных.
