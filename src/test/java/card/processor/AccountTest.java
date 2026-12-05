package card.processor;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

public class AccountTest {

    @Test
    public void accountBalanceTest() {
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> new Account(BigDecimal.valueOf(-100), BigDecimal.valueOf(100))
        );
    }
}
