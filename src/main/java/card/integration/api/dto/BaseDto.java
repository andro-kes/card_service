package card.integration.api.dto;

import card.library.enums.Actions;

public interface BaseDto {
    public String buildPayload();
    public int getClientId();
    public Actions getAction();
}
