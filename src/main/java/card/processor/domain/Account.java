package card.processor.domain;

import card.processor.enums.AccountMode;
import card.processor.enums.PurchaseDecision;
import card.processor.enums.TransactionType;
import lombok.Getter;
import lombok.Setter;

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
    @Setter
    private BigDecimal limit;

    @Getter
    @Setter
    private AccountMode mode = AccountMode.DEBIT;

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

    /**
     * Получение общего баланса
     * собственные средства + лимит
     *
     * @return сумма общего баланса
     */
    public BigDecimal getCommonBalance() {
        return balance.add(limit);
    }

    /**
     * обновляет баланс счета карты
     * @param amount сумма транзакции
     * @param type тип транзакции
     * @return решение по операции
     * @throws IllegalArgumentException при некорректном типе транзакции
     */
    public PurchaseDecision update(BigDecimal amount, TransactionType type) throws IllegalArgumentException {
        validateAmount(amount);

        return switch (type) {
            case CREDIT -> credit(amount);
            case DEBIT -> debit(amount);
            default -> throw new IllegalArgumentException("incorrect transaction type");
        };
    }

    // снятие средств
    private PurchaseDecision debit(BigDecimal amount) throws IllegalArgumentException {
        BigDecimal commonBalance = getCommonBalance();
        if (commonBalance.subtract(amount).signum() < 0) {
            return PurchaseDecision.DECLINED;
        }

        balance = balance.subtract(amount);
        switchModeAfterOperation();
        return PurchaseDecision.POSTED;
    }

    // пополнение средств
    private PurchaseDecision credit(BigDecimal amount) throws IllegalArgumentException {
        balance = balance.add(amount);
        switchModeAfterOperation();
        return PurchaseDecision.POSTED;
    }

    private void validateAmount(BigDecimal amount) {
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("negative amount");
        }
    }

    private void switchModeAfterOperation() {
        BigDecimal commonBalance = getCommonBalance();
        if (commonBalance.compareTo(limit) < 0) {
            setMode(AccountMode.CREDIT);
            return;
        }
        setMode(AccountMode.DEBIT);
    }
}
