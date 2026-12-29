package card.integration.services;

import card.library.events.CreateCardResultEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

@Service
public class KafkaConsumerService {

    private static final Logger log = LoggerFactory.getLogger(KafkaConsumerService.class);
    private final JsonMapper jsonMapper;

    public KafkaConsumerService(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    @KafkaListener(topics = "card.results.v1", groupId = "card-integration")
    public void consumeEvent(String message) {
        var event = jsonMapper.readValue(message, CreateCardResultEvent.class);
        log.info("Результат выпуска карты по заявке {} — {}", event.applicationId(), event.status());
    }
}
