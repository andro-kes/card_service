package card.integration;

import card.integration.api.ApplicationController;
import card.integration.api.dto.CreateCardDto;
import card.library.enums.Actions;
import card.library.events.CreateCardEvent;
import card.library.events.CreateCardResultEvent;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class CardEventTest {

    private final JsonMapper mapper = JsonMapper.shared();

    @Test
    void commandAndResultRoundTrip() {
        var event = new CreateCardEvent();
        event.setApplicationId("123");
        event.setApplicationDate(LocalDate.now());
        event.getData().put("action", Actions.CREATE_CARD);
        event.getData().put("client_id", 1);
        event.getData().put("limit", "12.30");
        var command = mapper.readValue(event.buildEvent(mapper), CreateCardEvent.class);
        assertEquals("CREATE_CARD", command.getData().get("action"));
        assertEquals(1, command.getData().get("client_id"));
        assertEquals("12.30", command.getData().get("limit"));

        var result = new CreateCardResultEvent("123", "COMPLETED", 1, "7000000001", 2, null);
        assertEquals(result, mapper.readValue(mapper.writeValueAsString(result), CreateCardResultEvent.class));
    }

    @Test
    void rejectInvalidLimits() {
        var controller = new ApplicationController(null);
        for (String amount : new String[]{"-1", "0.001", "92233720368547758.08", "null"}) {
            var data = mapper.readValue("""
                    {"client":"test","limit":%s}
                    """.formatted(amount), CreateCardDto.class);
            assertEquals(400, controller.createCard(data).getStatusCode().value());
        }
    }
}
