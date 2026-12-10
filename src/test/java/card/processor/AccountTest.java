package card.processor;

import card.processor.domain.Account;
import card.processor.domain.Card;
import card.processor.domain.TransactionType;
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

    @Test
    public void  purchaseTest() {
        Card card = new Card(new BigDecimal(100_000));
        card.processTransaction(new BigDecimal(1_000), TransactionType.DEBIT);
        Assertions.assertEquals(
                new BigDecimal(99_000),
                card.getAccount().getCommonBalance()
        );
    }
}
