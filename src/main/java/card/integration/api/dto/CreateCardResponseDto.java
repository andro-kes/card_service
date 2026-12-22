package card.integration.api.dto;

import lombok.Getter;
import lombok.Setter;

public class CreateCardResponseDto {

    @Getter
    @Setter
    private String client;

    @Getter
    @Setter
    private String cardNumber;

    @Getter
    @Setter
    private String  message;
}
