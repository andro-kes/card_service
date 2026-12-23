create schema applications;

create type applications.actions as enum (
    'CREATE_CARD'
);

create table applications.applications (
    id varchar(255) primary key,
    action applications.actions not null,
    client varchar(255) not null,
    card_number varchar(255),
    payload text
);