package card.integration.api.dto;

import card.integration.enums.Actions;
import lombok.Getter;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.util.Map;

public class CreateCardDto implements BaseDto {
    /**
     * DTO для создания карты
     */

    private final JsonMapper jsonMapper;

    @Getter
    private String client;

    @Getter
    private BigDecimal limit;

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
