package card.integration.persistence.entity;

import card.integration.enums.Actions;
import jakarta.persistence.*;
import lombok.Getter;

import java.io.Serializable;

@Entity
@Table(name = "workflow.tasks")
@IdClass(WorkflowTaskEntity.TaskId.class)
public class WorkflowTaskEntity {

    @Enumerated(EnumType.STRING)
    @Column(name = "action")
    @Id
    private Actions action;

    @Getter
    @Column(name = "task")
    @Id
    private String task;

    @Column(name = "priority")
    private int priority;

    public static class TaskId implements Serializable {
        private Actions action;
        private String task;

        public TaskId(Actions action, String task) {
            this.action = action;
            this.task = task;
        }
    }

}
