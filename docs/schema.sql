-- Целевая структура на конец SO6 для проверки на пустой PostgreSQL.
-- В приложении разнести по миграциям DBO1, SO5 и SO6. Здесь нет стартовых данных.
BEGIN;
CREATE SCHEMA integration;
CREATE SCHEMA workflow;
CREATE SCHEMA processor;
CREATE SCHEMA accountant;

CREATE TABLE processor.clients (
    id text PRIMARY KEY,
    name text NOT NULL
);
CREATE TABLE integration.applications (
    id text PRIMARY KEY,
    client_id text NOT NULL REFERENCES processor.clients,
    request_key text NOT NULL CHECK (length(btrim(request_key)) BETWEEN 1 AND 128),
    card_number text,
    payload jsonb NOT NULL CHECK (jsonb_typeof(payload) = 'object'),
    created_at timestamptz NOT NULL DEFAULT now(),
    status text NOT NULL CHECK (status IN ('PENDING','ISSUED','POSTED','DECLINED','FAILED')),
    reason text,
    result jsonb,
    UNIQUE (client_id, request_key),
    UNIQUE (id, client_id),
    CHECK ((status = 'PENDING') = (result IS NULL)),
    CHECK ((status IN ('DECLINED','FAILED')) = (reason IS NOT NULL)),
    CHECK (status <> 'ISSUED' OR card_number IS NOT NULL)
);
CREATE TABLE workflow.process (
    id text PRIMARY KEY,
    application_id text NOT NULL UNIQUE REFERENCES integration.applications,
    process_name text NOT NULL CHECK (process_name IN ('CREATE_CARD','CARD_TRANSACTION')),
    status text NOT NULL CHECK (status IN ('RUNNING','COMPLETED','FAILED'))
);
CREATE TABLE workflow.process_task (
    id text PRIMARY KEY,
    process_id text NOT NULL REFERENCES workflow.process,
    step_no smallint NOT NULL CHECK (step_no > 0),
    task_name text NOT NULL CHECK (task_name IN ('ISSUE_CARD','OPEN_ACCOUNT','PROCESS_TRANSACTION','RETURN_RESULT')),
    status text NOT NULL CHECK (status IN ('BLOCKED','READY','RUNNING','DONE','SKIPPED','FAILED')),
    UNIQUE (process_id, step_no),
    UNIQUE (process_id, task_name)
);
CREATE INDEX ready_tasks ON workflow.process_task(process_id, step_no) WHERE status = 'READY';
CREATE TABLE integration.outbox (
    message_id text PRIMARY KEY,
    application_id text NOT NULL UNIQUE REFERENCES integration.applications,
    message_key text NOT NULL,
    payload jsonb NOT NULL,
    created_at timestamptz NOT NULL DEFAULT now(),
    published_at timestamptz
);
CREATE INDEX pending_commands ON integration.outbox(created_at, message_id) WHERE published_at IS NULL;

-- В DBO1 account_id допускает NULL для промежуточного ISSUED.
-- SO5 открывает счета прежним картам, добавляет FK и NOT NULL, переводит карты в ACTIVE.
CREATE TABLE processor.accounts (
    id text PRIMARY KEY,
    balance bigint NOT NULL DEFAULT 0,
    mode text NOT NULL DEFAULT 'DEBIT' CHECK (mode IN ('DEBIT','CREDIT')),
    CHECK ((balance < 0) = (mode = 'CREDIT'))
);
CREATE TABLE processor.cards (
    id text PRIMARY KEY,
    number text NOT NULL UNIQUE,
    client_id text NOT NULL REFERENCES processor.clients,
    application_id text NOT NULL UNIQUE,
    account_id text NOT NULL UNIQUE REFERENCES processor.accounts,
    limit_amount bigint NOT NULL CHECK (limit_amount >= 0),
    status text NOT NULL CHECK (status IN ('ACTIVE','BLOCKED')),
    UNIQUE (client_id, account_id),
    FOREIGN KEY (application_id, client_id) REFERENCES integration.applications(id, client_id)
);
CREATE TABLE processor.command_results (
    command_id text PRIMARY KEY,
    application_id text NOT NULL UNIQUE REFERENCES integration.applications,
    operation_id text UNIQUE,
    decided_at timestamptz NOT NULL DEFAULT now(),
    result jsonb NOT NULL
);
CREATE TABLE processor.outbox (
    message_id text PRIMARY KEY,
    command_id text NOT NULL REFERENCES processor.command_results,
    topic text NOT NULL CHECK (topic IN ('card.results.v1','card.events.v1')),
    message_key text NOT NULL,
    payload jsonb NOT NULL,
    created_at timestamptz NOT NULL DEFAULT now(),
    published_at timestamptz,
    UNIQUE (command_id, topic)
);
CREATE INDEX pending_results ON processor.outbox(created_at, message_id) WHERE published_at IS NULL;

-- SO6. id совпадает с event_id. Движение отказа всегда равно нулю.
CREATE TABLE accountant.transactions (
    id text PRIMARY KEY,
    operation_id text NOT NULL UNIQUE REFERENCES processor.command_results(operation_id),
    client_id text NOT NULL REFERENCES processor.clients,
    account_id text NOT NULL REFERENCES processor.accounts,
    type text NOT NULL CHECK (type IN ('DEBIT','CREDIT')),
    amount bigint NOT NULL CHECK (amount > 0),
    balance_delta bigint NOT NULL,
    balance_after bigint NOT NULL,
    decided_at timestamptz NOT NULL,
    status text NOT NULL CHECK (status IN ('POSTED','DECLINED')),
    reason text,
    FOREIGN KEY (client_id, account_id) REFERENCES processor.cards(client_id, account_id),
    CHECK ((status = 'DECLINED') = (reason IS NOT NULL)),
    CHECK (balance_delta = CASE WHEN status = 'DECLINED' THEN 0
                                WHEN type = 'DEBIT' THEN -amount ELSE amount END)
);
CREATE INDEX account_history ON accountant.transactions(account_id, decided_at);
COMMIT;
