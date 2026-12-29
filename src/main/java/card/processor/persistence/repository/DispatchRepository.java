package card.processor.persistence.repository;

import card.library.events.CreateCardResultEvent;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class DispatchRepository {

    private final JdbcTemplate jdbcTemplate;

    public DispatchRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public record Task(int id, String name) { }

    public String lockProcess(String applicationId) {
        return jdbcTemplate.queryForObject("""
                select status from workflow.process
                where application_id = ? and process_name = 'CREATE_CARD'
                for update
                """, String.class, applicationId);
    }

    public List<Task> getUnprocessedTasksByApplicationId(String applicationId) {
        String sql = """
                select pt.id, pt.task from workflow.process_task pt
                join workflow.process p on pt.process_id = p.id
                join workflow.tasks t on t.action = p.process_name and t.task = pt.task
                where p.application_id = ? and pt.status = 'UNPROCESSED'
                order by t.priority
                """;
        return jdbcTemplate.query(sql, (rs, row) ->
                new Task(rs.getInt("id"), rs.getString("task")), applicationId);
    }

    public void setTaskStatus(int taskId, String status) {
        jdbcTemplate.update("update workflow.process_task set status = ? where id = ?", status, taskId);
    }

    public void setCardId(String applicationId, int cardId) {
        jdbcTemplate.update("update workflow.process set card_id = ? where application_id = ?",
                cardId, applicationId);
    }

    public void finishProcess(String applicationId, String status, String reason) {
        if ("COMPLETED".equals(status)) {
            int updated = jdbcTemplate.update("""
                    update public.applications a set card_number = c.number
                    from workflow.process p join public.cards c on p.card_id = c.id
                    where p.application_id = a.id and a.id = ? and a.client_id = c.client_id
                      and a.card_number is null
                      and (
                          select count(*) = 2 and bool_and(pt.status = 'COMPLETED'
                              and pt.task in ('VALIDATION', 'PROCESS_CARD'))
                          from workflow.process_task pt where pt.process_id = p.id
                      )
                    """, applicationId);
            if (updated != 1) {
                throw new IllegalStateException("Нельзя завершить выпуск карты по заявке " + applicationId);
            }
        }

        jdbcTemplate.update("""
                update workflow.process set status = ?, reason = ? where application_id = ?
                """, status, reason, applicationId);
    }

    public CreateCardResultEvent getResult(String applicationId) {
        return jdbcTemplate.queryForObject("""
                select p.status, p.reason, c.id, c.number, c.account_id
                from workflow.process p
                left join public.cards c on p.card_id = c.id
                where p.application_id = ?
                """, (rs, row) -> new CreateCardResultEvent(applicationId, rs.getString("status"),
                rs.getObject("id", Integer.class), rs.getString("number"),
                rs.getObject("account_id", Integer.class), rs.getString("reason")), applicationId);
    }
}
