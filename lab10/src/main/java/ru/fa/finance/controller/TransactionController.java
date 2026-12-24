package ru.fa.finance.controller;

import java.util.*;
import java.math.BigDecimal;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import ru.fa.finance.service.TransactionService;
import ru.fa.finance.dto.NewTransaction;
import ru.fa.finance.domain.TransactionEntity;

@RestController
@RequestMapping("/api")
public class TransactionController {
    private final TransactionService service;

    public TransactionController(TransactionService service) {
        this.service = service;
    }

    @PostMapping("/transactions")
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionEntity create(@Valid @RequestBody NewTransaction input) {
        return service.create(input);
    }

    @GetMapping("/transactions")
    public List<TransactionEntity> list() { return service.all(); }

    @GetMapping("/transactions/{id}")
    public ResponseEntity<TransactionEntity> get(@PathVariable UUID id) {
        return ResponseEntity.of(service.find(id));
    }

    @DeleteMapping("/transactions/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        return service.delete(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @GetMapping("/reports/summary")
    public Map<String, BigDecimal> summary() { return service.summary(); }

    @GetMapping("/reports/by-category")
    public Map<String, BigDecimal> categories() { return service.byCategory(); }
}
