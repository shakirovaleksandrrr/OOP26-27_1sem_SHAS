package ru.fa.finance;

import java.lang.reflect.Method;
import java.util.*;

public class AnnotationReportExporter {
    public String export(List<?> objects) throws ReflectiveOperationException {
        if (objects.isEmpty()) return "";

        // Порядок методов в getMethods() может отличаться от порядка в файле.
        Class<?> type = objects.getFirst().getClass();
        List<Method> columns = new ArrayList<>();
        for (Method method : type.getMethods()) {
            if (method.isAnnotationPresent(ReportColumn.class)) {
                if (method.getParameterCount() != 0 || method.getReturnType() == void.class) {
                    throw new IllegalArgumentException("Нужен геттер: " + method.getName());
                }
                columns.add(method);
            }
        }
        columns.sort(Comparator.comparingInt(m -> m.getAnnotation(ReportColumn.class).order()));
        if (columns.isEmpty()) throw new IllegalArgumentException("Нет столбцов");

        StringJoiner header = new StringJoiner(" | ");
        for (Method column : columns) {
            header.add(column.getAnnotation(ReportColumn.class).name());
        }
        StringJoiner table = new StringJoiner("\n");
        table.add(header.toString());
        for (Object item : objects) {
            if (!type.isInstance(item)) throw new IllegalArgumentException("Разные типы строк");
            StringJoiner row = new StringJoiner(" | ");
            for (Method column : columns) {
                row.add(String.valueOf(column.invoke(item)));
            }
            table.add(row.toString());
        }
        return table.toString();
    }
}
