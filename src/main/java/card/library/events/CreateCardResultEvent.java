package card.library.events;

import com.fasterxml.jackson.annotation.JsonProperty;

public record CreateCardResultEvent(
        @JsonProperty("application_id") String applicationId,
        String status,
        @JsonProperty("card_id") Integer cardId,
        @JsonProperty("card_number") String cardNumber,
        @JsonProperty("account_id") Integer accountId,
        String reason
) { }
