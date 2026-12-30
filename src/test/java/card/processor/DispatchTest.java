package card.processor;

import card.library.enums.Actions;
import card.library.events.CreateCardEvent;
import card.library.events.CreateCardResultEvent;
import card.processor.dispatch.Dispatch;
import card.processor.handlers.TaskHandler;
import card.processor.handlers.TaskKey;
import card.processor.persistence.entity.MoneyConverter;
import card.processor.persistence.repository.DispatchRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DispatchTest {

    private final List<String> calls = new ArrayList<>();
    private final CreateCardEvent event = new CreateCardEvent();
    private final DispatchRepository repo = new DispatchRepository(null) {
        private String status = "PENDING";

        public String lockProcess(String id) { return status; }

        public List<Task> getUnprocessedTasksByApplicationId(String id) {
            return List.of(new Task(1, "VALIDATION"), new Task(2, "PROCESS_CARD"));
        }

        public void setTaskStatus(int id, String status) { calls.add(id + ":" + status); }

        public void finishProcess(String id, String status, String reason) { this.status = status; }

        public CreateCardResultEvent getResult(String id) {
            return new CreateCardResultEvent(id, status, 1, "7000000001", 2, null);
        }
    };

    private TaskHandler handler(String name, boolean fail) {
        return new TaskHandler() {
            public TaskKey getTaskKey() { return new TaskKey(name, Actions.CREATE_CARD); }

            public void execute(CreateCardEvent event) {
                calls.add(name);
                if (fail) throw new IllegalArgumentException("Клиент не зарегистрирован");
            }
        };
    }

    private Dispatch dispatch(boolean fail) {
        event.setApplicationId("123");
        event.getData().put("action", "CREATE_CARD");
        return new Dispatch(repo, List.of(handler("PROCESS_CARD", false), handler("VALIDATION", fail)));
    }

    @Test
    void issueOnce() {
        var dispatch = dispatch(false);
        var result = dispatch.processEvent(event);
        assertEquals("COMPLETED", result.status());
        assertEquals(result, dispatch.processEvent(event));
        assertEquals(List.of("VALIDATION", "1:COMPLETED", "PROCESS_CARD", "2:COMPLETED"), calls);
    }

    @Test
    void stopAfterValidationFailure() {
        assertEquals("FAILED", dispatch(true).processEvent(event).status());
        assertEquals(List.of("VALIDATION", "1:FAILED"), calls);
    }

    @Test
    void convertMoneyExactly() {
        var converter = new MoneyConverter();
        assertEquals(1230L, converter.convertToDatabaseColumn(new BigDecimal("12.30")));
        assertEquals(new BigDecimal("12.30"), converter.convertToEntityAttribute(1230L));
        assertThrows(ArithmeticException.class, () -> converter.convertToDatabaseColumn(new BigDecimal("0.001")));
    }
}
