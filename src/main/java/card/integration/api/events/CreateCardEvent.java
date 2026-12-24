package card.integration.api.events;

import lombok.Getter;
import lombok.Setter;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class CreateCardEvent {

    @Setter
    @Getter
    private String applicationId;

    @Setter
    @Getter
    private LocalDate applicationDate;

    @Setter
    @Getter
    private String client;

    @Setter
    @Getter
    private BigDecimal limit;

    public String buildEvent(JsonMapper jsonMapper) {
        Map<String, Object> event = new HashMap<>();

        // header
        event.put("application_id", applicationId);
        event.put("application_date", applicationDate);

        // data
        Map<String, Object> data = new HashMap<>();
        data.put("client", client);
        data.put("limit", limit);
        event.put("data", data);

        return jsonMapper.writeValueAsString(event);
    }
}
