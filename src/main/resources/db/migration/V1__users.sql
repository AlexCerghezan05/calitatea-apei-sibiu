-- Accounts: abonat and admin. A vizitator has no account.
create table users (
    id            bigint generated always as identity primary key,
    email         varchar(320) not null unique,
    password_hash varchar(100) not null,
    role          varchar(16)  not null check (role in ('ABONAT', 'ADMIN')),
    created_at    timestamptz  not null default now()
);
