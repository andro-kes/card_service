create schema workflow;

create type workflow.workflow_status as enum (
    'PENDING',
    'COMPLETED',
    'FAILED'
);

create type workflow.task_status as enum (
    'UNPROCESSED',
    'AWAITING',
    'COMPLETED',
    'FAILED'
)

create table workflow.process (
    id int auto_increment primary key,
    application_id varchar(255) references applications.application(id) not null,
    status workflow.workflow_status not null default 'PENDING'
);

create table workflow.tasks (
    action applications.actions not null,
    task varchar(255) not null,
    priority int not null,

    primary key (action, task)
);

create table workflow.process_task (
    id int auto_increment primary key,
    process_id int references workflow.process(id) not null,
    task varchar(255) not null,
    status workflow.task_status not null default 'UNPROCESSED'
);
