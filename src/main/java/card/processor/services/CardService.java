package card.processor.services;

import card.library.events.CreateCardEvent;
import card.library.utils.RandomUtil;
import card.processor.persistence.entity.CardEntity;
import card.processor.persistence.repository.CardRepository;
import card.processor.persistence.repository.DispatchRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class CardService {

    private final CardRepository cardRepo;
    private final DispatchRepository dispatchRepo;

    public CardService(CardRepository cardRepo, DispatchRepository dispatchRepo) {
        this.cardRepo = cardRepo;
        this.dispatchRepo = dispatchRepo;
    }

    public void createCard(CreateCardEvent event, int accountId) {
        var data = event.getData();
        CardEntity entity = new CardEntity();
        entity.setAccountId(accountId);
        entity.setLimit(new BigDecimal(data.get("limit").toString()));

        String cardNumber = RandomUtil.generateCardNumber();
        entity.setNumber(cardNumber);

        entity.setClientId((Integer) data.get("client_id"));

        var card = cardRepo.save(entity);
        dispatchRepo.setCardId(event.getApplicationId(), card.getId());
    }
}
