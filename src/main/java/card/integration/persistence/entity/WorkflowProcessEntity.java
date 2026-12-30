package card.integration.persistence.entity;

import card.integration.enums.WorkflowProcessStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(schema = "workflow", name = "process")
public class WorkflowProcessEntity {

    @Getter
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    private int id;

    @Setter
    @Getter
    @Column(name = "application_id")
    private String applicationId;

    @Setter
    @Getter
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private WorkflowProcessStatus status = WorkflowProcessStatus.PENDING;

    @Setter
    @Column(name = "process_name")
    private String processName;

}
