# Лабораторная работа № 12. Модульное тестирование и покрытие кода

## 1. Цель работы

Проверить корректность переводов и расчёта комиссии. Реализовать ограничение дневных расходов методом TDD и оценить полноту проверок с помощью JaCoCo.

## 2. Объекты тестирования

Для проверки использованы классы кошелька из работы №4, тарифы из работы №11 и сервис учёта расходов. В проекте Maven основной код размещён в src/main/java, тестовые классы — в src/test/java. Тесты выполнялись на JDK 21 с использованием JUnit и Mockito.

## 3. Проверка перевода

Перед каждым тестом метод с аннотацией @BeforeEach регистрирует два кошелька. На первом находится 10 руб., второй пуст. В первом сценарии переводится весь остаток. Во втором запрошенная сумма превышает доступную на одну копейку.

*Листинг 1. Проверка состояния после отказа в переводе*

```java
@Test
void insufficientFundsLeaveBothBalancesUnchanged() {
    assertThrows(InsufficientFundsException.class,
            () -> service.transfer("1", "2", new BigDecimal("10.01")));
    assertEquals(BigDecimal.TEN, source.getBalance());
    assertEquals(BigDecimal.ZERO, target.getBalance());
}
```

assertThrows выполняет переданное действие и проверяет тип исключения. Выражение () -> откладывает вызов transfer до момента проверки. После перехваченного исключения выполняются обе проверки остатков.

| Сценарий | Остатки после выполнения |
| --- | --- |
| Перевод 10 руб. | На первом кошельке 0 руб., на втором 10 руб. |
| Перевод 10,01 руб. | Получено InsufficientFundsException. Остатки равны 10 и 0 руб. |

Проверка двух остатков позволяет обнаружить как ошибочное списание при отказе, так и потерю средств между списанием и зачислением.

## 4. Параметризованные тесты

*Листинг 2. Проверка суммы операции в TransactionTest*

```java
@ParameterizedTest
@CsvSource({"0,false", "-1,false", "0.01,true", "1000,true"})
void checksAmount(String amount, boolean valid) {
    if (valid) assertDoesNotThrow(() -> expense(amount));
    else assertThrows(IllegalArgumentException.class, () -> expense(amount));
}
```

Набор @CsvSource задаёт четыре отдельных запуска. Значения −1 и 0 отклонены конструктором. Для 0,01 и 1 000 создание операции прошло без исключений. Дополнительно проверены равенство и хеш-коды двух одинаковых записей, сортировка сумм 10, 2 и 5 и комиссии трёх тарифов.

## 5. Изоляция сервиса с помощью Mockito

В TransactionServiceTest вместо реального хранилища использован объект, созданный через mock(TransactionRepository.class). Вызов when(...).thenReturn(...) задаёт ответ на чтение списка. Проверка verify фиксирует обращение к репозиторию.

*Листинг 3. Чтение операций и отклонение расхода*

```java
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
```

При расходе 300 руб. и лимите 500 руб. новая покупка на 200,01 руб. должна быть отклонена. Проверка never().save(any()) подтверждает, что запись не была передана в хранилище до выброса исключения.

## 6. Разработка дневного лимита методом TDD

До изменения сервиса метод addExpense сразу сохранял покупку. Первым изменением стал тест, в котором ожидался отказ при превышении лимита на одну копейку. На исходной реализации исключение не возникало.

| Этап | Что изменилось и что показал тест |
| --- | --- |
| RED d9da30c | После обеда за 300 руб. расход 200,01 при лимите 500 прошёл. Тест ожидал исключение и упал. |
| GREEN 06a5ad5 | Перед сохранением сложил расходы за дату операции. При превышении лимита запись отклоняется. Оба теста прошли. |
| REFACTOR 25bb7b0 | Вынес сумму за дату в spentOn. Повторный запуск тех же тестов прошёл. |

## 7. Реализация после рефакторинга

*Листинг 4. Расчёт расходов за дату и проверка лимита*

```java
private BigDecimal spentOn(java.time.LocalDate date) {
    BigDecimal total = BigDecimal.ZERO;
    for (Transaction old : expenses()) {
        if (old.date().equals(date)) {
            total = total.add(old.amount());
        }
    }
    return total;
}

public void addExpense(Transaction expense) {
    BigDecimal total = spentOn(expense.date()).add(expense.amount());
    if (total.compareTo(dailyLimit) > 0) {
        throw new IllegalArgumentException("Превышен дневной лимит");
    }
    repository.save(expense);
}
```

spentOn перебирает сохранённые расходы. В сумму попадают только операции с датой новой покупки. Для проверки берётся дата из самой операции. Это важно при добавлении покупки за прошлый день.

Метод addExpense прибавляет новую сумму и сравнивает результат с dailyLimit. Условие > 0 пропускает точное равенство. При превышении выполняется throw, поэтому до repository.save выполнение не доходит.

Для сравнения используется compareTo. При точном равенстве результат равен нулю, поэтому запись разрешена. Это условие проверено отдельным тестом.

## 8. Анализ покрытия

После рефакторинга у TransactionService оставались две непроверенные ветви из шести. Добавил расход за вчера на 500 руб. и сегодняшний платёж ровно на остаток лимита. Проверил через verify, что сервис сохранил именно этот платёж.

*Листинг 5. Дополнительная проверка граничного значения*

```java
@Test
void acceptsExactLimitAndIgnoresYesterday() {
    var yesterday = new Transaction(today.minusDays(1), new BigDecimal("500"), "Книги");
    when(repository.findAll()).thenReturn(List.of(yesterday, lunch));
    var taxi = new Transaction(today, new BigDecimal("200"), "Такси");
    service.addExpense(taxi);
    verify(repository).save(taxi);
}
```

Вчерашние 500 руб. исключаются по дате. За сегодняшний день уже потрачено 300 руб. С новой поездкой получается ровно 500 руб. Метод save должен получить объект taxi. Этот сценарий обнаружил бы сразу две возможные ошибки — суммирование всех дней и запрет расхода на точной границе.

## 9. Результаты запуска

| Тестовый класс | Количество успешно выполненных проверок |
| --- | --- |
| WalletServiceTest | 2 |
| TransactionTest | 7, включая четыре набора параметров |
| TransactionServiceTest | 3 |
| Всего | 12, ошибок и пропусков нет |

После выполнения Maven verify в TransactionService покрыты все шесть ветвей. По проекту JaCoCo зафиксировал выполнение 77 из 123 строк, то есть около 63 %. Результаты JUnit сохранены в target/surefire-reports, отчёт покрытия — в target/site/jacoco/index.html.

## 10. Вывод

Тесты подтвердили сохранение остатков при неудачном переводе и правильную обработку дневного лимита. Анализ покрытия выявил пропущенный сценарий с расходом за другую дату. Само выполнение строки кода не гарантирует верного результата. Например, для проверки перевода потребовалось сравнить остатки на обоих кошельках.
