create schema applications;

create table applications.applications (
    id varchar(255) primary key,
    action varchar(255) not null,
    client_id int,
    card_number varchar(255),
    payload jsonb not null
);
