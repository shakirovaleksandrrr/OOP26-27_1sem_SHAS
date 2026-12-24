package ru.fa.finance;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.test.context.ActiveProfiles;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ApiTest {
    @Autowired
    TestRestTemplate http;

    @Test
    void transactionLifecycle() {
        String url = "/api/transactions";
        var data = Map.of("date", "2026-09-01", "type", "EXPENSE", "amount", 300, "category", "Food");
        var response = http.postForEntity(url, data, Map.class);
        assertEquals(201, response.getStatusCode().value());
        String item = url + "/" + response.getBody().get("id");
        assertEquals(1, http.getForObject(url, Object[].class).length);
        assertEquals("Food", http.getForObject(item, Map.class).get("category"));
        var summary = http.getForObject("/api/reports/summary", Map.class);
        assertEquals(-300.0, ((Number) summary.get("balance")).doubleValue());
        var categories = http.getForObject("/api/reports/by-category", Map.class);
        assertEquals(300.0, ((Number) categories.get("Food")).doubleValue());
        http.delete(item);
        assertEquals(404, http.getForEntity(item, String.class).getStatusCode().value());
        assertEquals(400, http.postForEntity(url, Map.of(), String.class).getStatusCode().value());
    }
}

@ActiveProfiles("memory")
class MemoryApiTest extends ApiTest {}
