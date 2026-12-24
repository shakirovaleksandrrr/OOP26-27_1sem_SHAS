package ru.fa.finance.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record NewTransaction(@NotNull LocalDate date, @NotNull Type type,
                             @NotNull @Positive @Digits(integer = 12, fraction = 2) BigDecimal amount,
                             @NotBlank @Size(max = 100) String category,
                             @Size(max = 255) String description) {
    public enum Type { INCOME, EXPENSE }
}
