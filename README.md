# Лабораторные работы по ООП

1 семестр, Java 21.

| Работа | Тема | Отчёт |
| --- | --- | --- |
| [№ 3](lab03/) | Наследование, интерфейсы и полиморфизм | [DOCX](lab03/report/REPORT_LAB03.docx) |
| [№ 4](lab04/) | Обработка исключений | [DOCX](lab04/report/REPORT_LAB04.docx) |
| [№ 5](lab05/) | Коллекции и обобщения | [DOCX](lab05/report/REPORT_LAB05.docx) |
| [№ 6](lab06/) | Работа с файлами и кодировками | [DOCX](lab06/report/REPORT_LAB06.docx) |
| [№ 7](lab07/) | Лямбда-выражения и Stream API | [DOCX](lab07/report/REPORT_LAB07.docx) |
| [№ 8](lab08/) | Аннотации и рефлексия | [DOCX](lab08/report/REPORT_LAB08.docx) |
| [№ 9](lab09/) | Модульная система Java | [DOCX](lab09/report/REPORT_LAB09.docx) |
| [№ 10](lab10/) | Spring Boot и REST API | [DOCX](lab10/report/REPORT_LAB10.docx) |
| [№ 11](lab11/) | Паттерны проектирования и SOLID | [DOCX](lab11/report/REPORT_LAB11.docx) |
| [№ 12](lab12/) | Модульные тесты, TDD и покрытие кода | [DOCX](lab12/report/REPORT_LAB12.docx) |

## Запуск в Windows

Для запуска нужна JDK 21. В папке каждой работы есть `run.bat` для запуска программы и `run_tests.bat` для проверки.

Из корня репозитория можно собрать все работы через `build_all.bat` или запустить все тесты через `run_all_tests.bat`.

В №9 при запуске показана ожидаемая ошибка доступа к внутреннему пакету. После неё скрипт собирает образ Java.

Для №10 и №12 при первом запуске нужен интернет. Maven Wrapper скачает зависимости. В №10 сервер запускается на http://localhost:8080, примеры запросов есть в [requests.http](lab10/requests.http). Для хранения в памяти вместо H2 выполните `run.bat --spring.profiles.active=memory`. Остановка сервера — Ctrl+C.

В №12 после запуска откройте `lab12/target/site/jacoco/index.html`, чтобы посмотреть покрытие кода.
