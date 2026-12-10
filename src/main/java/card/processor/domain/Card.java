package card.processor.domain;

import card.processor.enums.CardStatus;
import card.processor.enums.TransactionType;
import lombok.Getter;
import card.processor.utils.RandomUtil;

import java.math.BigDecimal;

import static card.processor.enums.CardStatus.ACTIVE;
import static card.processor.enums.CardStatus.BLOCKED;

public class Card {
    @Getter
    private final String accountNumber = RandomUtil.generateCardNumber();

    @Getter
    private final Account account;

    @Getter
    private CardStatus status = ACTIVE;

    public Card(BigDecimal limit) {
        account = new Account(BigDecimal.ZERO, limit);
    }

    /**
     * Обработка новой транзакции по карте
     *
     * @param amount сумма транзакции
     * @param type тип транзакции
     */
    public void processTransaction(BigDecimal amount, TransactionType type) {
        if (status == BLOCKED) {
            // decline operation
            return;
        }
        try {
            account.update(amount, type);
        } catch (IllegalArgumentException e) {
            // обработка ошибки
            System.out.println(e.getMessage());
        }
    }

    public void changeCardStatus(CardStatus status) {
        this.status = status;
    }
}
