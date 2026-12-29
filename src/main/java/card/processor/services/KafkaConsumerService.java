package card.processor.services;

import card.library.events.CreateCardEvent;
import card.processor.dispatch.Dispatch;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

@Service
public class KafkaConsumerService {

    private final JsonMapper jsonMapper;
    private final Dispatch dispatch;
    private final KafkaProducerService producerService;

    public KafkaConsumerService(JsonMapper jsonMapper, Dispatch dispatch, KafkaProducerService producerService) {
        this.jsonMapper = jsonMapper;
        this.dispatch = dispatch;
        this.producerService = producerService;
    }

    @KafkaListener(topics = "card.commands.v1", groupId = "card-processor", concurrency = "3")
    public void consumeEvent(String message) {
        var event = jsonMapper.readValue(message, CreateCardEvent.class);
        producerService.sendEvent(dispatch.processEvent(event));
    }
}
