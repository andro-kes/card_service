package card.processor.handlers;

import card.library.enums.Actions;
import card.library.events.CreateCardEvent;
import card.processor.services.AccountService;
import card.processor.services.CardService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Component;

@Component
public class CreateCardHandler implements TaskHandler {

    private final AccountService accountService;
    private final CardService cardService;

    public CreateCardHandler(AccountService accountService, CardService cardService) {
        this.accountService = accountService;
        this.cardService = cardService;
    }

    @Override
    public TaskKey getTaskKey() {
        return new TaskKey("PROCESS_CARD", Actions.CREATE_CARD);
    }

    @Override
    @Transactional
    public void execute(CreateCardEvent event) {
        var accountId = accountService.createAccount();
        cardService.createCard(event, accountId);
    }
}
