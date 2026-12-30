-- PostgreSQL сохраняет данные, внешние ключи и связанные с таблицами последовательности.
alter type processor.account_mode set schema public;
alter table processor.clients set schema public;
alter table processor.accounts set schema public;
alter table processor.cards set schema public;
alter table applications.applications set schema public;

-- Восстановить номер, если старый consumer ещё не успел получить результат.
update public.applications a
set card_number = c.number
from workflow.process p
join public.cards c on c.id = p.card_id
where p.application_id = a.id and p.status = 'COMPLETED'
  and a.client_id = c.client_id and a.card_number is null;

drop schema applications restrict;
drop schema processor restrict;
