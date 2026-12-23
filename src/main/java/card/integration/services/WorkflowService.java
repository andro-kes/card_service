package card.integration.services;

import card.integration.enums.Actions;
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

    private WorkflowProcessRepository processRepo;
    private WorkflowTaskRepository taskRepo;
    private WorkflowProcessTaskRepository processTaskRepo;

    /**
     * Create workflow process by application
     */
    @Transactional
    public void createWorkflowProcessAndTasks(String applicationId, Actions action) throws RuntimeException {
        WorkflowProcessEntity entity = new WorkflowProcessEntity();
        entity.setApplicationId(applicationId);
        var tasksByPriority = taskRepo.findByActionOrderByPriorityAsc(action);

        try {
            var process = processRepo.save(entity);

            // создаем задачи для процесса
            for (WorkflowTaskEntity task : tasksByPriority) {
                createProcessTask(process.getId(), task.getTask());
            }
        } catch (Exception e) {
            throw new RuntimeException("Не удалось создать process: ".concat(e.getMessage()));
        }
    }

    public void createProcessTask(int processId, String task) throws RuntimeException {
        var processTask = new WorkflowProcessTaskEntity();
        processTask.setProcessId(processId);
        processTask.setTask(task);
        processTaskRepo.save(processTask);
    }
}
