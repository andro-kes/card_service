package card.integration.api.dto;

import card.library.enums.Actions;

public interface BaseDto {
    public String buildPayload();
    public String getClient();
    public Actions getAction();
}
