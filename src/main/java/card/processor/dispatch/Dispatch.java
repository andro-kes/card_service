package card.processor.dispatch;

import card.library.enums.Actions;
import card.library.events.CreateCardEvent;
import card.library.events.CreateCardResultEvent;
import card.processor.handlers.TaskHandler;
import card.processor.handlers.TaskKey;
import card.processor.persistence.repository.DispatchRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class Dispatch {

    private final DispatchRepository dispatchRepo;
    private final Map<TaskKey, TaskHandler> taskMapper;

    public Dispatch(DispatchRepository dispatchRepo, List<TaskHandler> taskHandlers) {
        this.dispatchRepo = dispatchRepo;

        this.taskMapper = taskHandlers.stream()
                .collect(Collectors.toMap(
                        TaskHandler::getTaskKey,
                        handler -> handler
                ));
    }

    public CreateCardResultEvent processEvent(CreateCardEvent event) {
        String applicationId = event.getApplicationId();
        // повторная доставка после сохранения карты или сбоя отправки ответа
        if (!"PENDING".equals(dispatchRepo.lockProcess(applicationId))) {
            return dispatchRepo.getResult(applicationId);
        }

        var action = Actions.valueOf(event.getData().get("action").toString());
        var tasks = dispatchRepo.getUnprocessedTasksByApplicationId(applicationId);
        if (tasks.isEmpty()) {
            throw new IllegalStateException("Нет задач для заявки " + applicationId);
        }

        for (var task : tasks) {
            var key = new TaskKey(task.name(), action);
            var handler = taskMapper.get(key);
            if (handler == null) {
                throw new IllegalStateException("Некорректная задача " + key);
            }

            try {
                dispatchRepo.setTaskStatus(task.id(), "AWAITING");
                handler.execute(event);
            } catch (IllegalArgumentException ex) {
                if (!"VALIDATION".equals(task.name())) {
                    throw ex;
                }
                dispatchRepo.setTaskStatus(task.id(), "FAILED");
                dispatchRepo.finishProcess(applicationId, "FAILED", ex.getMessage());
                return dispatchRepo.getResult(applicationId);
            }
            dispatchRepo.setTaskStatus(task.id(), "COMPLETED");
        }

        dispatchRepo.finishProcess(applicationId, "COMPLETED", null);
        var result = dispatchRepo.getResult(applicationId);
        if (result.cardId() == null) {
            throw new IllegalStateException("Карта не создана");
        }
        return result;
    }
}
