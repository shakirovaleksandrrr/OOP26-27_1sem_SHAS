# Лабораторная работа № 9. Модульная система Java

## 1. Цель работы

Разделить финансовое приложение на модули и исследовать доступ к публичным классам и закрытым полям. Собрать собственную среду выполнения с помощью jlink.

## 2. Структура приложения

В finance-core размещены модель операции, сервис комиссии и внутренний калькулятор. В finance-reflect вынесена проверка доступа к полю. Точка входа Main находится в finance-cli.

*Листинг 1. Зависимости модулей*

```text
cli → core     cli → reflect → core
```

*Листинг 2. Содержимое трёх файлов module-info.java*

```text
module ru.fa.finance.core {
    exports ru.fa.finance.model;
    exports ru.fa.finance.service;
}
module ru.fa.finance.reflect {
    requires ru.fa.finance.core;
    exports ru.fa.finance.reflect;
}
module ru.fa.finance.cli {
    requires ru.fa.finance.core;
    requires ru.fa.finance.reflect;
}
```

Директива requires задаёт зависимость от другого модуля. Директива exports определяет пакеты, открытые для обычных обращений извне. Модуль core экспортирует модель и сервис. Пакет с формулой комиссии остался внутренним.

Сборка выполнена в порядке core, reflect, cli. При компиляции каждого следующего модуля уже собранные зависимости передавались через --module-path.

## 3. Проверка доступа к классам

*Листинг 3. Вызов сервиса из модуля cli*

```java
public class Main {
    public static void main(String[] args) throws ReflectiveOperationException {
        var operation = new Transaction(1500);
        System.out.println("Комиссия: " + FeeService.calculate(operation));
        Inspector.inspect(operation);
    }
}
```

Внутри сервиса operation.amount() возвращает 1500. Калькулятор делит число на 100 и получает 15. Здесь оба операнда целые, поэтому для 1599 результат тоже был бы 15. Для задачи о границах модулей выбран пример с целой комиссией.

Для второго опыта в скрипте сборки создан файл Probe.java с прямым импортом InternalCalculator. Через --patch-module проверочный класс был добавлен к модулю cli. Компилятор отклонил импорт с сообщением «package ru.fa.finance.internal is not visible». Диагностика сохранена в out/access.txt.

## 4. Рефлексивный доступ

*Листинг 4. Проверка поля amount в Inspector*

```java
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
```

Открытый метод amount() позволял получить значение операции в обоих опытах. При обращении к закрытому полю с тем же именем getDeclaredField нашёл его описание, но trySetAccessible() при первом запуске вернул false.

## 5. Сравнение режимов запуска

При повторном запуске параметр --add-opens разрешил модулю reflect обращаться к закрытым членам классов пакета model. Эквивалентная запись в дескрипторе core приведена ниже.

*Листинг 5. Выборочное открытие пакета*

```text
opens ru.fa.finance.model to ru.fa.finance.reflect;
```

| Условия опыта | Полученный результат |
| --- | --- |
| Обычный запуск | Комиссия 15 руб. Поле amount закрыто. |
| Прямой импорт из internal | Компилятор отклонил импорт. |
| Запуск с --add-opens | Прочитано значение amount, равное 1500. |
| Запуск из образа jlink | Комиссия 15 руб. Поле снова закрыто. |

## 6. Автоматический модуль и образ приложения

В папке legacy есть небольшой класс без module-info.java. Скрипт компилирует его отдельно и упаковывает в JAR. Команда ниже показывает, под каким именем Java сможет использовать архив на пути модулей.

*Листинг 6. Исследование архива*

```text
jar --describe-module --file out/legacy-utils.jar
```

Для legacy-utils.jar команда jar --describe-module вывела legacy.utils automatic. Имя выведено из имени файла, своего дескриптора у архива нет.

Имя получено из имени файла с заменой дефиса на точку. Архив использовался отдельно от трёх явных модулей приложения.

jlink собрал образ размером 48 800 356 байт на JDK 21. Команда out\image\bin\java.exe -m ru.fa.finance.cli/ru.fa.finance.cli.Main снова показала комиссию 15 и закрытое поле. При таком запуске используется Java из образа.

## 7. Вывод

Обычный вызов сервиса и прямой импорт его внутренней реализации дали разные результаты при одинаковой зависимости от core. Для чтения закрытого поля понадобилось отдельное разрешение. Запуск из образа воспроизвёл исходный результат без дополнительных прав доступа.
