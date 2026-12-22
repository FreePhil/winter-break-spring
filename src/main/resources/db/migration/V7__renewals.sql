alter table loans add column renewals integer not null default 0 check (renewals between 0 and 1);
