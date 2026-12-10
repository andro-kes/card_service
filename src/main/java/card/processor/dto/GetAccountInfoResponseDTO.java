package card.processor.dto;

import lombok.Getter;

import java.math.BigDecimal;

public class GetAccountInfoResponseDTO {

    @Getter
    private BigDecimal balance;

    @Getter
    private BigDecimal limit;

    public GetAccountInfoResponseDTO setBalance(BigDecimal amount) {
        this.balance = amount;
        return this;
    }

    public GetAccountInfoResponseDTO setLimit(BigDecimal amount) {
        this.limit = amount;
        return this;
    }
}
