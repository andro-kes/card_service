package card.integration.api.dto;

import card.library.enums.Actions;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.util.Map;

public class CreateCardDto implements BaseDto {
    /**
     * DTO для создания карты
     */

    private final JsonMapper jsonMapper;

    @JsonProperty("client")
    @Getter
    private Integer clientId;

    @JsonProperty("limit")
    @Getter
    private BigDecimal limit;

    @JsonProperty(value = "action", access = JsonProperty.Access.READ_ONLY)
    @Getter
    private final Actions action = Actions.CREATE_CARD;

    public CreateCardDto() {
        this.jsonMapper = JsonMapper.shared();
    }

    public String buildPayload() {
        return jsonMapper.writeValueAsString(
                Map.of("limit", limit));
    }
}
