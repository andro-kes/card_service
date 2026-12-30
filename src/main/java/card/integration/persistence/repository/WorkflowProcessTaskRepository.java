package card.integration.persistence.repository;

import card.integration.persistence.entity.WorkflowProcessTaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkflowProcessTaskRepository extends JpaRepository<WorkflowProcessTaskEntity, Integer> {
}
