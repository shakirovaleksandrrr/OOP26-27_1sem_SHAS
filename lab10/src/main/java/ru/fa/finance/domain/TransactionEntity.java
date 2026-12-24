package ru.fa.finance.domain;

import jakarta.persistence.*;
import ru.fa.finance.dto.NewTransaction;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "operations")
public class TransactionEntity {
    @Id
    private UUID id;
    private LocalDate date;
    @Enumerated(EnumType.STRING)
    private NewTransaction.Type type;
    @Column(precision = 14, scale = 2)
    private BigDecimal amount;
    private String category;
    private String description;

    protected TransactionEntity() {}

    public TransactionEntity(NewTransaction input) {
        id = UUID.randomUUID();
        date = input.date();
        type = input.type();
        amount = input.amount();
        category = input.category();
        description = input.description();
    }

    public UUID getId() { return id; }
    public LocalDate getDate() { return date; }
    public NewTransaction.Type getType() { return type; }
    public BigDecimal getAmount() { return amount; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
}
