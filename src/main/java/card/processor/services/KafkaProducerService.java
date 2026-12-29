package card.processor.services;

import card.library.events.CreateCardResultEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

@Service
public class KafkaProducerService {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper jsonMapper;

    public KafkaProducerService(KafkaTemplate<String, String> kafkaTemplate, JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendEvent(CreateCardResultEvent result) {
        kafkaTemplate.send("card.results.v1", result.applicationId(),
                jsonMapper.writeValueAsString(result)).join();
    }
}
