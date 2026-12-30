package card.integration.services;

import card.integration.api.dto.CreateCardDto;
import card.integration.persistence.entity.ApplicationEntity;
import card.integration.persistence.repository.ApplicationRepository;
import card.library.events.CreateCardResultEvent;
import card.library.utils.RandomUtil;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepo;
    private final WorkflowService workflowService;
    private final ApplicationEventPublisher publisher;

    public ApplicationService(ApplicationRepository repo, WorkflowService workflowService,
                              ApplicationEventPublisher publisher) {
        this.applicationRepo = repo;
        this.workflowService = workflowService;
        this.publisher = publisher;
    }

    @Transactional
    public String createApplication(CreateCardDto data) {
        String applicationId = RandomUtil.generateApplicationId();
        Integer clientId = applicationRepo.findClient(data.getClientId());
        var entity = new ApplicationEntity(applicationId, clientId, null, data.getAction(), data.buildPayload());
        applicationRepo.saveAndFlush(entity);
        workflowService.createWorkflowProcessAndTasks(applicationId, data.getAction());

        // отправляем событие только после успешной транзакции
        publisher.publishEvent(entity);
        return applicationId;
    }

    public Optional<CreateCardResultEvent> getResult(String applicationId) {
        return applicationRepo.getResult(applicationId);
    }
}
