package card.integration.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record CreateTransactionResponseDTO (

        @JsonProperty("application_id") String applicationId,
        String status
){}
