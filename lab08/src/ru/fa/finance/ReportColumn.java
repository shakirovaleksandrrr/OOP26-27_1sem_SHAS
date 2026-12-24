package ru.fa.finance;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface ReportColumn {
    String name();
    int order();
}
