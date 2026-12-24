package card.integration.api;

import card.integration.api.dto.CreateCardDto;
import card.integration.api.dto.CreateCardResponseDto;
import card.integration.api.events.CreateCardEvent;
import card.integration.services.ApplicationService;
import card.integration.services.KafkaProducerService;
import card.integration.services.WorkflowService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;

@RestController
public class ApplicationController {

    private final JsonMapper jsonMapper;
    private final ApplicationService applicationService;
    private final WorkflowService workflowService;
    private final KafkaProducerService kafkaProducerService;

    public ApplicationController(
            JsonMapper jsonMapper,
            ApplicationService applicationService,
            WorkflowService workflowService,
            KafkaProducerService kafkaProducerService)
    {
        this.jsonMapper = jsonMapper;
        this.applicationService = applicationService;
        this.workflowService = workflowService;
        this.kafkaProducerService = kafkaProducerService;
    }

    @PostMapping("/cards/")
    public ResponseEntity<CreateCardResponseDto> createCard(@RequestBody CreateCardDto data) {
        CreateCardResponseDto response = new CreateCardResponseDto();
        response.setClient(data.getClient());

        // создаем application и workflow
        try {
            String applicationId = applicationService.createApplication(data);
            workflowService.createWorkflowProcessAndTasks(applicationId, data.getAction());

            // при успехе формируем и кидаем событие в applications-topic
            CreateCardEvent event = new CreateCardEvent();
            event.setApplicationId(applicationId);
            event.setApplicationDate(LocalDate.now());
            event.setClient(data.getClient());
            event.setLimit(data.getLimit());
            kafkaProducerService.sendMessage(event.buildEvent(jsonMapper));
        } catch (RuntimeException e) {
            response.setMessage(e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
        }

        return ResponseEntity.ok(response);
    }
}
