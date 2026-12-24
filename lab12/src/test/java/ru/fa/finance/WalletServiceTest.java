package ru.fa.finance;

import edu.course.lab04.model.Wallet;
import edu.course.lab04.service.WalletService;
import edu.course.lab04.exception.InsufficientFundsException;
import java.math.BigDecimal;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class WalletServiceTest {
    private final WalletService service = new WalletService();
    private final Wallet source = new Wallet("1", "Иван", BigDecimal.TEN);
    private final Wallet target = new Wallet("2", "Анна", BigDecimal.ZERO);

    @BeforeEach
    void setUp() {
        service.registerWallet(source);
        service.registerWallet(target);
    }

    @Test
    void transfersEntireBalance() throws InsufficientFundsException {
        service.transfer("1", "2", BigDecimal.TEN);
        assertEquals(BigDecimal.ZERO, source.getBalance());
        assertEquals(BigDecimal.TEN, target.getBalance());
    }

    @Test
    void insufficientFundsLeaveBothBalancesUnchanged() {
        assertThrows(InsufficientFundsException.class,
                () -> service.transfer("1", "2", new BigDecimal("10.01")));
        assertEquals(BigDecimal.TEN, source.getBalance());
        assertEquals(BigDecimal.ZERO, target.getBalance());
    }
}
