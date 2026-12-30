package card.integration.persistence.entity;

import card.library.enums.Actions;
import jakarta.persistence.*;
import lombok.Getter;

import java.io.Serializable;

@Entity
@Table(schema = "workflow", name = "tasks")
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

    public record TaskId(Actions action, String task) implements Serializable { }
}
