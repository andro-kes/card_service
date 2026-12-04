package card.processor;

import lombok.Getter;

import java.math.BigDecimal;

public class Account {
    /**
     * Класс Account содержит логику по работе со счетом карты:
     * balance - собственные средства пользователя
     * limit - лимит на отрицательный остаток по карте, на который происходит начисление процентов
     */
    @Getter
    private BigDecimal balance;

    @Getter
    private BigDecimal limit;

    public Account(BigDecimal balance, BigDecimal limit) {
        this.balance = balance;
        this.limit = limit;
    }

    public BigDecimal getCommonBalance() {
        return balance.add(limit);
    }
}
