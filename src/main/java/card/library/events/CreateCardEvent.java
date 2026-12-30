package card.library.events;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class CreateCardEvent {

    @JsonProperty("application_id")
    @Setter
    @Getter
    private String applicationId;

    @JsonProperty("application_date")
    @Setter
    @Getter
    private LocalDate applicationDate;

    @JsonProperty("data")
    @Setter
    @Getter
    private Map<String, Object> data = new HashMap<>();

    public String buildEvent(JsonMapper jsonMapper) {
        Map<String, Object> event = new HashMap<>();

        // header
        event.put("application_id", applicationId);
        event.put("application_date", applicationDate);

        // data
        event.put("data", data);

        return jsonMapper.writeValueAsString(event);
    }
}
