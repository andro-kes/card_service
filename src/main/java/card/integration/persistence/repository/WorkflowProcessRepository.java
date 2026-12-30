package card.integration.persistence.repository;

import card.integration.persistence.entity.WorkflowProcessEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WorkflowProcessRepository extends JpaRepository<WorkflowProcessEntity, Integer> {
}
