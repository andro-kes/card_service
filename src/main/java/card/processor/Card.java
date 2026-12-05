package card.processor;

import lombok.Getter;
import card.processor.utils.RandomUtil;
import lombok.Setter;

import java.math.BigDecimal;

public class Card {
    @Getter
    private final String accountNumber = RandomUtil.generateCardNumber();

    @Getter
    @Setter
    private Account account;

    public Card(BigDecimal limit) {
        setAccount(new Account(BigDecimal.ZERO, limit));
    }
}
