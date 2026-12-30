alter table public.cards add column status null default 'ACTIVE'
check (status in ('ACTIVE', 'BLOCKED'))

update public.cards set status = 'ACTIVE' where status is null

alter table public.cards rename column "limit" to limit