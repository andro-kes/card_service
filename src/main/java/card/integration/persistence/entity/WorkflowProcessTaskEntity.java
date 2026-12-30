package card.integration.persistence.entity;

import card.integration.enums.WorkflowTaskStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(schema = "workflow", name = "process_task")
public class WorkflowProcessTaskEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Setter
    @Getter
    @Column(name = "process_id")
    private int processId;

    @Setter
    @Getter
    @Column(name = "task")
    private String task;

    @Setter
    @Getter
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private WorkflowTaskStatus status = WorkflowTaskStatus.UNPROCESSED;

}
