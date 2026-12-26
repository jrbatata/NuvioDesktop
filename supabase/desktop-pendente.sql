-- Kino desktop: server functions the desktop calls and schema-minimo.sql does not have.
-- NOT APPLIED. Review it, then run it once in the Supabase SQL Editor, after schema-minimo.sql.
-- Safe to run again. Every table is private per user through row level security, and the
-- functions run with the caller's own rights, as in schema-minimo.sql.
--
-- Until it runs, the desktop keeps these only on the computer: library, watched marks,
-- settings, home catalog order, collections and calendar.
--
-- Left out on purpose:
--   * provider credentials and media servers: they would store passwords and tokens in
--     plain text, so they need an encryption decision first;
--   * profile PIN: needs hashing and an attempt limit;
--   * registered devices, supporter catalogs and watch party: not part of Kino today.

-- ---------------------------------------------------------------- tables

create table if not exists public.library_items (
  user_id uuid not null default auth.uid() references auth.users (id) on delete cascade,
  profile_id int not null default 1,
  content_id text not null,
  content_type text not null,
  name text not null default '',
  poster text,
  poster_shape text not null default 'POSTER',
  background text,
  logo text,
  description text,
  release_info text,
  imdb_rating real,
  genres jsonb not null default '[]',
  addon_base_url text,
  added_at bigint not null default 0,
  status text,
  status_updated_at bigint,
  primary key (user_id, profile_id, content_id, content_type)
);

create table if not exists public.library_events (
  event_id bigint generated always as identity primary key,
  operation text not null check (operation in ('upsert', 'delete')),
  like public.library_items including defaults
);
create index if not exists library_events_owner
  on public.library_events (user_id, profile_id, event_id);

create table if not exists public.watched_items (
  user_id uuid not null default auth.uid() references auth.users (id) on delete cascade,
  profile_id int not null default 1,
  content_id text not null,
  content_type text not null,
  title text not null default '',
  season int,
  episode int,
  watched_at bigint not null default 0
);
-- A film has no season or episode, and two nulls would otherwise count as different.
create unique index if not exists watched_items_key on public.watched_items
  (user_id, profile_id, content_id, coalesce(season, -1), coalesce(episode, -1));

create table if not exists public.watched_events (
  event_id bigint generated always as identity primary key,
  operation text not null check (operation in ('upsert', 'delete')),
  like public.watched_items including defaults
);
create index if not exists watched_events_owner
  on public.watched_events (user_id, profile_id, event_id);

-- One JSON document per profile and kind: settings, home catalogs, collections.
create table if not exists public.profile_documents (
  user_id uuid not null default auth.uid() references auth.users (id) on delete cascade,
  profile_id int not null default 1,
  kind text not null check (kind in ('settings', 'home_catalogs', 'collections')),
  platform text not null default '',
  body jsonb not null,
  updated_at timestamptz not null default now(),
  primary key (user_id, profile_id, kind, platform)
);

create table if not exists public.calendar_series (
  user_id uuid not null default auth.uid() references auth.users (id) on delete cascade,
  profile_id int not null default 1,
  content_id text not null,
  content_type text not null default 'series',
  name text not null default '',
  poster text,
  background text,
  logo text,
  episodes jsonb not null default '[]',
  fetched_at bigint not null default 0,
  next_refresh_at bigint not null default 0,
  updated_at timestamptz not null default now(),
  primary key (user_id, profile_id, content_id)
);

-- ---------------------------------------------------------------- security

do $$
declare t text;
begin
  foreach t in array array['library_items', 'library_events', 'watched_items', 'watched_events',
                           'profile_documents', 'calendar_series'] loop
    execute format('alter table public.%I enable row level security', t);
    execute format('drop policy if exists owner_only on public.%I', t);
    execute format(
      'create policy owner_only on public.%I for all to authenticated
         using (user_id = auth.uid()) with check (user_id = auth.uid())', t);
    execute format('revoke all on public.%I from anon', t);
    execute format('grant select, insert, update, delete on public.%I to authenticated', t);
  end loop;
end $$;

-- ---------------------------------------------------------------- change logs

create or replace function public.log_library_item() returns trigger
language plpgsql set search_path = public as $$
declare r public.library_items;
begin
  if tg_op = 'DELETE' then
    r := old;
    -- Deleting the account cascades here; there is nobody left to tell.
    if auth.uid() is null then return old; end if;
  else
    r := new;
  end if;
  insert into public.library_events
    (operation, user_id, profile_id, content_id, content_type, name, poster, poster_shape,
     background, logo, description, release_info, imdb_rating, genres, addon_base_url,
     added_at, status, status_updated_at)
  values
    (case when tg_op = 'DELETE' then 'delete' else 'upsert' end, r.user_id, r.profile_id,
     r.content_id, r.content_type, r.name, r.poster, r.poster_shape, r.background, r.logo,
     r.description, r.release_info, r.imdb_rating, r.genres, r.addon_base_url, r.added_at,
     r.status, r.status_updated_at);
  return r;
end $$;

drop trigger if exists library_item_log on public.library_items;
create trigger library_item_log
  after insert or update or delete on public.library_items
  for each row execute function public.log_library_item();

create or replace function public.log_watched_item() returns trigger
language plpgsql set search_path = public as $$
declare r public.watched_items;
begin
  if tg_op = 'DELETE' then
    r := old;
    if auth.uid() is null then return old; end if;
  else
    r := new;
  end if;
  insert into public.watched_events
    (operation, user_id, profile_id, content_id, content_type, title, season, episode, watched_at)
  values
    (case when tg_op = 'DELETE' then 'delete' else 'upsert' end, r.user_id, r.profile_id,
     r.content_id, r.content_type, r.title, r.season, r.episode, r.watched_at);
  return r;
end $$;

drop trigger if exists watched_item_log on public.watched_items;
create trigger watched_item_log
  after insert or update or delete on public.watched_items
  for each row execute function public.log_watched_item();

-- ---------------------------------------------------------------- library

create or replace function public.sync_push_library_items(
  p_items jsonb, p_profile_id int default 1, p_origin_client_id text default null
) returns void
language sql set search_path = public as $$
  insert into public.library_items
    (profile_id, content_id, content_type, name, poster, poster_shape, background, logo,
     description, release_info, imdb_rating, genres, addon_base_url, added_at, status,
     status_updated_at)
  select p_profile_id, content_id, content_type, coalesce(name, ''), poster,
         coalesce(poster_shape, 'POSTER'), background, logo, description, release_info,
         imdb_rating, coalesce(genres, '[]'), addon_base_url, coalesce(added_at, 0), status,
         status_updated_at
  from jsonb_to_recordset(p_items) as x(
    content_id text, content_type text, name text, poster text, poster_shape text,
    background text, logo text, description text, release_info text, imdb_rating real,
    genres jsonb, addon_base_url text, added_at bigint, status text, status_updated_at bigint)
  on conflict (user_id, profile_id, content_id, content_type) do update set
    name = excluded.name, poster = excluded.poster, poster_shape = excluded.poster_shape,
    background = excluded.background, logo = excluded.logo, description = excluded.description,
    release_info = excluded.release_info, imdb_rating = excluded.imdb_rating,
    genres = excluded.genres, addon_base_url = excluded.addon_base_url,
    added_at = excluded.added_at, status = excluded.status,
    status_updated_at = excluded.status_updated_at
$$;

create or replace function public.sync_delete_library_items(
  p_keys jsonb, p_profile_id int default 1, p_origin_client_id text default null
) returns void
language sql set search_path = public as $$
  delete from public.library_items i
  using jsonb_to_recordset(p_keys) as k(content_id text, content_type text)
  where i.user_id = auth.uid() and i.profile_id = p_profile_id
    and i.content_id = k.content_id and i.content_type = k.content_type
$$;

create or replace function public.sync_pull_library(
  p_profile_id int default 1, p_limit int default 500, p_offset int default 0
) returns setof public.library_items
language sql stable set search_path = public as $$
  select * from public.library_items
  where user_id = auth.uid() and profile_id = p_profile_id
  order by added_at desc, content_id, content_type
  limit p_limit offset p_offset
$$;

create or replace function public.sync_get_library_delta_cursor(p_profile_id int default 1)
returns bigint
language sql stable set search_path = public as $$
  select coalesce(max(event_id), 0) from public.library_events
  where user_id = auth.uid() and profile_id = p_profile_id
$$;

create or replace function public.sync_pull_library_delta(
  p_profile_id int default 1, p_since_event_id bigint default 0, p_limit int default 500
) returns setof public.library_events
language sql stable set search_path = public as $$
  select * from public.library_events
  where user_id = auth.uid() and profile_id = p_profile_id and event_id > p_since_event_id
  order by event_id
  limit p_limit
$$;

-- ---------------------------------------------------------------- watched

create or replace function public.sync_push_watched_items(
  p_items jsonb, p_profile_id int default 1, p_origin_client_id text default null
) returns void
language sql set search_path = public as $$
  insert into public.watched_items as w
    (profile_id, content_id, content_type, title, season, episode, watched_at)
  select p_profile_id, content_id, content_type, coalesce(title, ''), season, episode,
         coalesce(watched_at, 0)
  from jsonb_to_recordset(p_items) as x(
    content_id text, content_type text, title text, season int, episode int, watched_at bigint)
  on conflict (user_id, profile_id, content_id, coalesce(season, -1), coalesce(episode, -1))
  do update set content_type = excluded.content_type, title = excluded.title,
                watched_at = excluded.watched_at
  where excluded.watched_at >= w.watched_at
$$;

create or replace function public.sync_delete_watched_items(
  p_keys jsonb, p_profile_id int default 1, p_origin_client_id text default null
) returns void
language sql set search_path = public as $$
  delete from public.watched_items w
  using jsonb_to_recordset(p_keys) as k(content_id text, season int, episode int)
  where w.user_id = auth.uid() and w.profile_id = p_profile_id
    and w.content_id = k.content_id
    and w.season is not distinct from k.season
    and w.episode is not distinct from k.episode
$$;

create or replace function public.sync_pull_watched_items(
  p_profile_id int default 1, p_page int default 1, p_page_size int default 500
) returns setof public.watched_items
language sql stable set search_path = public as $$
  select * from public.watched_items
  where user_id = auth.uid() and profile_id = p_profile_id
  order by watched_at desc, content_id, season, episode
  limit p_page_size offset greatest(p_page - 1, 0) * p_page_size
$$;

create or replace function public.sync_get_watched_items_delta_cursor(p_profile_id int default 1)
returns bigint
language sql stable set search_path = public as $$
  select coalesce(max(event_id), 0) from public.watched_events
  where user_id = auth.uid() and profile_id = p_profile_id
$$;

create or replace function public.sync_pull_watched_items_delta(
  p_profile_id int default 1, p_since_event_id bigint default 0, p_limit int default 500
) returns setof public.watched_events
language sql stable set search_path = public as $$
  select * from public.watched_events
  where user_id = auth.uid() and profile_id = p_profile_id and event_id > p_since_event_id
  order by event_id
  limit p_limit
$$;

-- ---------------------------------------------------------------- documents

create or replace function public.sync_push_profile_settings_blob(
  p_settings_json jsonb, p_profile_id int default 1, p_platform text default '',
  p_origin_client_id text default null
) returns void
language sql set search_path = public as $$
  insert into public.profile_documents (profile_id, kind, platform, body)
  values (p_profile_id, 'settings', p_platform, p_settings_json)
  on conflict (user_id, profile_id, kind, platform)
  do update set body = excluded.body, updated_at = now()
$$;

create or replace function public.sync_pull_profile_settings_blob(
  p_profile_id int default 1, p_platform text default ''
) returns table (profile_id int, settings_json jsonb, updated_at timestamptz)
language sql stable set search_path = public as $$
  select d.profile_id, d.body, d.updated_at from public.profile_documents d
  where d.user_id = auth.uid() and d.profile_id = p_profile_id
    and d.kind = 'settings' and d.platform = p_platform
$$;

create or replace function public.sync_push_home_catalog_settings(
  p_settings_json jsonb, p_profile_id int default 1, p_platform text default '',
  p_origin_client_id text default null
) returns void
language sql set search_path = public as $$
  insert into public.profile_documents (profile_id, kind, platform, body)
  values (p_profile_id, 'home_catalogs', p_platform, p_settings_json)
  on conflict (user_id, profile_id, kind, platform)
  do update set body = excluded.body, updated_at = now()
$$;

create or replace function public.sync_pull_home_catalog_settings(
  p_profile_id int default 1, p_platform text default ''
) returns table (profile_id int, settings_json jsonb, updated_at timestamptz)
language sql stable set search_path = public as $$
  select d.profile_id, d.body, d.updated_at from public.profile_documents d
  where d.user_id = auth.uid() and d.profile_id = p_profile_id
    and d.kind = 'home_catalogs' and d.platform = p_platform
$$;

create or replace function public.sync_push_collections(
  p_collections_json jsonb, p_profile_id int default 1, p_origin_client_id text default null
) returns void
language sql set search_path = public as $$
  insert into public.profile_documents (profile_id, kind, body)
  values (p_profile_id, 'collections', p_collections_json)
  on conflict (user_id, profile_id, kind, platform)
  do update set body = excluded.body, updated_at = now()
$$;

create or replace function public.sync_pull_collections(p_profile_id int default 1)
returns table (profile_id int, collections_json jsonb, updated_at timestamptz)
language sql stable set search_path = public as $$
  select d.profile_id, d.body, d.updated_at from public.profile_documents d
  where d.user_id = auth.uid() and d.profile_id = p_profile_id and d.kind = 'collections'
$$;

-- ---------------------------------------------------------------- calendar

create or replace function public.sync_push_calendar_series(
  p_series jsonb, p_profile_id int default 1
) returns void
language sql set search_path = public as $$
  insert into public.calendar_series
    (profile_id, content_id, content_type, name, poster, background, logo, episodes,
     fetched_at, next_refresh_at)
  select p_profile_id, content_id, coalesce(content_type, 'series'), coalesce(name, ''),
         poster, background, logo, coalesce(episodes, '[]'), coalesce(fetched_at, 0),
         coalesce(next_refresh_at, 0)
  from jsonb_to_recordset(p_series) as x(
    content_id text, content_type text, name text, poster text, background text, logo text,
    episodes jsonb, fetched_at bigint, next_refresh_at bigint)
  on conflict (user_id, profile_id, content_id) do update set
    content_type = excluded.content_type, name = excluded.name, poster = excluded.poster,
    background = excluded.background, logo = excluded.logo, episodes = excluded.episodes,
    fetched_at = excluded.fetched_at, next_refresh_at = excluded.next_refresh_at,
    updated_at = now()
$$;

create or replace function public.sync_pull_calendar_series(
  p_profile_id int default 1, p_since timestamptz default null
) returns setof public.calendar_series
language sql stable set search_path = public as $$
  select * from public.calendar_series
  where user_id = auth.uid() and profile_id = p_profile_id
    and (p_since is null or updated_at > p_since)
  order by updated_at
$$;

-- Makes the API see the new functions without a restart.
notify pgrst, 'reload schema';
