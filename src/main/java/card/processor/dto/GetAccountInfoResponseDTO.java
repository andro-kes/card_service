package card.processor.dto;

import card.processor.enums.AccountMode;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import tools.jackson.databind.annotation.JsonAppend;

import java.math.BigDecimal;

public class GetAccountInfoResponseDTO {

    @Getter
    @JsonProperty("balance")
    private BigDecimal balance;

    @Getter
    @JsonProperty("creditLimit")
    private BigDecimal limit;

    @Getter
    @JsonProperty("accountMode")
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
