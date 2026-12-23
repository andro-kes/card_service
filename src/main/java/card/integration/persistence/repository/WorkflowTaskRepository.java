package card.integration.persistence.repository;

import card.integration.enums.Actions;
import card.integration.persistence.entity.WorkflowTaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkflowTaskRepository extends JpaRepository<WorkflowTaskEntity, WorkflowTaskEntity.TaskId> {
    public List<WorkflowTaskEntity> findByActionOrderByPriorityAsc(Actions action);
}
