package card.integration.api.dto;

import card.library.enums.TransactionType;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record TransactionDTO (

    String client,
    @JsonProperty("card_number") String cardNumber,
    TransactionType type,
    BigDecimal amount

){}
