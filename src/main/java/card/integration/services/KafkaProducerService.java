package card.integration.services;

import card.integration.api.dto.CreateCardDto;
import card.integration.persistence.entity.ApplicationEntity;
import card.integration.persistence.repository.ApplicationRepository;
import card.library.events.CreateCardEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionalEventListener;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;

@Service
public class KafkaProducerService {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper jsonMapper;
    private final ApplicationRepository repo;

    public KafkaProducerService(KafkaTemplate<String, String> kafkaTemplate, JsonMapper jsonMapper,
                                ApplicationRepository repo) {
        this.repo = repo;
        this.jsonMapper = jsonMapper;
        this.kafkaTemplate = kafkaTemplate;
    }

    @TransactionalEventListener
    public void sendEvent(ApplicationEntity application) {
        var data = jsonMapper.readValue(application.getPayload(), CreateCardDto.class);
        var event = new CreateCardEvent();
        event.setApplicationId(application.getId());
        event.setApplicationDate(LocalDate.now());
        event.getData().put("client_id", application.getClientId());
        event.getData().put("limit", data.getLimit().toPlainString());
        event.getData().put("action", application.getAction());
        kafkaTemplate.send("card.commands.v1", event.getApplicationId(), event.buildEvent(jsonMapper));
    }

    // повтор после сбоя между commit и отправкой в Kafka
    @Scheduled(initialDelay = 60000, fixedDelay = 60000)
    public void resendPendingApplications() {
        repo.findPendingApplications().forEach(this::sendEvent);
    }
}
