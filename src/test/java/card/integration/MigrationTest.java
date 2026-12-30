package card.integration;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.sql.DriverManager;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MigrationTest {

    @Test
    @EnabledIfEnvironmentVariable(named = "TEST_DB_URL", matches = "jdbc:postgresql:.*")
    void migrateAndVerifyWorkflow() throws Exception {
        String url = System.getenv("TEST_DB_URL");
        String user = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");
        var flyway = Flyway.configure().dataSource(url, user, password).load();

        flyway.migrate();
        flyway.validate();
        assertEquals(0, flyway.migrate().migrationsExecuted);

        try (var connection = DriverManager.getConnection(url, user, password);
             var statement = connection.createStatement()) {
            connection.setAutoCommit(false);
            try {
                var schemas = statement.executeQuery("""
                        select to_regclass('public.applications') is not null
                           and to_regtype('public.account_mode') is not null
                           and to_regnamespace('processor') is null
                           and to_regnamespace('applications') is null
                        """);
                assertTrue(schemas.next());
                assertTrue(schemas.getBoolean(1));

                var tasks = new ArrayList<String>();
                var rows = statement.executeQuery("""
                        select task from workflow.tasks where action = 'CREATE_CARD' order by priority
                        """);
                while (rows.next()) {
                    tasks.add(rows.getString(1));
                }
                assertEquals(List.of("VALIDATION", "PROCESS_CARD"), tasks);

                var card = statement.executeQuery("""
                        with client as (
                            insert into public.clients (name) values ('migration-' || gen_random_uuid()) returning id
                        ), account as (
                            insert into public.accounts (balance, mode) values (0, 'DEBIT') returning id
                        )
                        insert into public.cards (number, client_id, "limit", account_id)
                        select gen_random_uuid()::text, client.id, 1234, account.id from client, account
                        returning "limit"
                        """);
                assertTrue(card.next());
                assertEquals(1234L, card.getLong(1));
            } finally {
                connection.rollback();
            }
        }
    }
}
