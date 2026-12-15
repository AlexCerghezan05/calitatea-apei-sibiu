-- Login attempts for the rate limit (D-006). The IP is stored, not used yet (Q-013).
-- How long rows are kept: Q-015.
create table login_attempts (
    id           bigint generated always as identity primary key,
    email        varchar(320) not null,
    ip           varchar(45)  not null,
    attempted_at timestamptz  not null default now(),
    succeeded    boolean      not null
);

create index login_attempts_email_time on login_attempts (email, attempted_at);
