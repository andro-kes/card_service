package card.processor.dto;

import card.processor.enums.AccountMode;
import lombok.Getter;

import java.math.BigDecimal;

public class GetAccountInfoResponseDTO {

    @Getter
    private BigDecimal balance;

    @Getter
    private BigDecimal limit;

    @Getter
    String mode;

    public GetAccountInfoResponseDTO setBalance(BigDecimal amount) {
        this.balance = amount;
        return this;
    }

    public GetAccountInfoResponseDTO setLimit(BigDecimal amount) {
        this.limit = amount;
        return this;
    }

    public GetAccountInfoResponseDTO setAccountMode(AccountMode mode) {
        this.mode = mode.name();
        return this;
    }
}
