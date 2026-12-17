package card.integration.api.dto;

import card.library.enums.TransactionType;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record TransactionDTO (

    // personal identifier of client
    String client,

    // number of card
    @JsonProperty("card_number") String cardNumber,

    // type of transaction (CREDIT, DEBIT)
    TransactionType type,

    // money
    BigDecimal amount

){}
