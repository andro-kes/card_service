package card.processor;

import lombok.Getter;

import java.math.BigDecimal;
import java.util.Objects;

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
        Objects.requireNonNull(balance, "null balance");
        Objects.requireNonNull(limit, "null limit");
        if (limit.signum() < 0) {
            throw new IllegalArgumentException("Negative limit");
        }
        if (balance.signum() < 0) {
            throw new IllegalArgumentException("Negative balance");
        }
        this.balance = balance;
        this.limit = limit;
    }

    public BigDecimal getCommonBalance() {
        return balance.add(limit);
    }
}
