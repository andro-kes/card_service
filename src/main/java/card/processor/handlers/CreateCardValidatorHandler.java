package card.processor.handlers;

import card.library.enums.Actions;
import card.library.events.CreateCardEvent;
import card.processor.persistence.repository.ClientRepository;
import org.springframework.stereotype.Component;

@Component
public class CreateCardValidatorHandler implements TaskHandler {

    private final ClientRepository clientRepo;

    public CreateCardValidatorHandler(ClientRepository clientRepo) {
        this.clientRepo = clientRepo;
    }

    @Override
    public TaskKey getTaskKey() {
        return new TaskKey("VALIDATION", Actions.CREATE_CARD);
    }

    @Override
    public void execute(CreateCardEvent event) throws IllegalArgumentException {
        Integer clientId = (Integer) event.getData().get("client_id");
        if (clientId == null || !clientRepo.existsById(clientId)) {
            throw new IllegalArgumentException("Клиент не зарегистрирован");
        }
    }
}
