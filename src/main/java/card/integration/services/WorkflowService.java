package card.integration.services;

import card.library.enums.Actions;
import card.integration.persistence.entity.WorkflowProcessEntity;
import card.integration.persistence.entity.WorkflowProcessTaskEntity;
import card.integration.persistence.entity.WorkflowTaskEntity;
import card.integration.persistence.repository.WorkflowProcessRepository;
import card.integration.persistence.repository.WorkflowProcessTaskRepository;
import card.integration.persistence.repository.WorkflowTaskRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class WorkflowService {

    private final WorkflowProcessRepository processRepo;
    private final WorkflowTaskRepository taskRepo;
    private final WorkflowProcessTaskRepository processTaskRepo;

    public WorkflowService(WorkflowProcessRepository processRepo,
                           WorkflowTaskRepository taskRepo,
                           WorkflowProcessTaskRepository processTaskRepo) {
        this.processRepo = processRepo;
        this.taskRepo = taskRepo;
        this.processTaskRepo = processTaskRepo;
    }

    /**
     * Create workflow process by application
     */
    @Transactional
    public void createWorkflowProcessAndTasks(String applicationId, Actions action) throws RuntimeException {
        WorkflowProcessEntity entity = new WorkflowProcessEntity();
        entity.setApplicationId(applicationId);
        entity.setProcessName(action.name());
        var tasksByPriority = taskRepo.findByActionOrderByPriorityAsc(action);

        if (tasksByPriority.isEmpty()) {
            throw new IllegalStateException("Нет задач для " + action);
        }

        var process = processRepo.save(entity);
        for (WorkflowTaskEntity task : tasksByPriority) {
            createProcessTask(process.getId(), task.getTask());
        }
    }

    public void createProcessTask(int processId, String task) throws RuntimeException {
        var processTask = new WorkflowProcessTaskEntity();
        processTask.setProcessId(processId);
        processTask.setTask(task);
        processTaskRepo.save(processTask);
    }
}
