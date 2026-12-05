package card.processor;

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
     * Выполение списания денег с баланса счета
     *
     * @param amount сумма покупки
     *
     * @return решение по операции
     *
     * @throws IllegalArgumentException при отрицательной сумме списания
     */
    public PurchaseDecision purchase(BigDecimal amount) throws IllegalArgumentException {
        validateAmount(amount);

        BigDecimal commonBalance = getCommonBalance();
        if (commonBalance.subtract(amount).signum() < 0) {
            return PurchaseDecision.DECLINED;
        }

        balance = balance.subtract(amount);
        switchModeAfterOperation();
        return PurchaseDecision.POSTED;
    }

    /**
     * Внесение средств на баланс собственных средств
     *
     * @param amount сумма пополнения
     *
     * @return решение по операции
     *
     * @throws IllegalArgumentException при отрицательной сумме
     */
    public PurchaseDecision deposit(BigDecimal amount) throws IllegalArgumentException {
        validateAmount(amount);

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
