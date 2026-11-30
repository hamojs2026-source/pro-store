-- ============================================================
-- Pro Store — Supabase schema
-- Run this once in the Supabase dashboard: SQL Editor -> New query -> Run.
-- Tables: categories, apps, ratings  (+ storage notes at the bottom)
-- ============================================================

create extension if not exists "pgcrypto";

-- ---------- categories ----------
create table if not exists public.categories (
    id          text primary key,               -- slug, e.g. 'simulation'
    name_ar     text not null,                  -- Arabic display name
    name_en     text default '',
    sort_order  int  default 0,
    created_at  timestamptz not null default now()
);

insert into public.categories (id, name_ar, name_en, sort_order) values
    ('games',        'ألعاب',    'Games',        1),
    ('simulation',   'محاكاة',   'Simulation',   2),
    ('racing',       'سباقات',   'Racing',       3),
    ('tools',        'أدوات',    'Tools',        4),
    ('education',    'تعليم',    'Education',    5),
    ('entertainment','ترفيه',    'Entertainment',6)
on conflict (id) do nothing;

-- ---------- apps ----------
create table if not exists public.apps (
    id              uuid primary key default gen_random_uuid(),
    name            text not null,
    developer       text not null default '',
    category        text not null references public.categories(id) default 'games',
    description     text not null default '',
    icon_url        text not null default '',          -- public URL (Storage or any CDN)
    download_url    text not null default '',          -- APK file URL / store link opened by the app
    screenshot_urls text[] not null default '{}',      -- array of public image URLs
    rating          numeric(2,1) not null default 0,   -- cached average, updated by you / a trigger
    ratings_count   int not null default 0,
    downloads       int not null default 0,
    size_mb         numeric(6,1) not null default 0,
    version         text not null default '1.0.0',
    featured        boolean not null default false,
    created_at      timestamptz not null default now()
);

create index if not exists apps_category_idx  on public.apps (category);
create index if not exists apps_downloads_idx on public.apps (downloads desc);
create index if not exists apps_featured_idx  on public.apps (featured) where featured;

-- ---------- ratings ----------
create table if not exists public.ratings (
    id          uuid primary key default gen_random_uuid(),
    app_id      uuid references public.apps(id) on delete cascade,
    app_name    text not null default '',       -- kept for locally-seeded apps without a UUID
    user_name   text not null default 'زائر',
    stars       int  not null check (stars between 1 and 5),
    comment     text not null default '',
    created_at  timestamptz not null default now()
);

create index if not exists ratings_app_idx on public.ratings (app_id);

-- Optional helper: recompute an app's cached average after new ratings.
-- Call manually or wire to a trigger later:
--   select public.refresh_app_rating('<app-uuid>');
create or replace function public.refresh_app_rating(target uuid)
returns void language sql as $$
    update public.apps a set
        rating = coalesce((select round(avg(stars)::numeric, 1) from public.ratings r where r.app_id = a.id), 0),
        ratings_count = (select count(*) from public.ratings r where r.app_id = a.id)
    where a.id = target;
$$;

-- ---------- Row Level Security ----------
-- Public store: anyone (anon key) may READ apps/categories and INSERT
-- apps/ratings from the app. Nobody can update/delete with the anon key.
-- Tighten these policies before a public launch (e.g. require auth for inserts).
alter table public.categories enable row level security;
alter table public.apps       enable row level security;
alter table public.ratings    enable row level security;

drop policy if exists "categories public read" on public.categories;
create policy "categories public read" on public.categories
    for select using (true);

drop policy if exists "apps public read" on public.apps;
create policy "apps public read" on public.apps
    for select using (true);

drop policy if exists "apps anon insert" on public.apps;
create policy "apps anon insert" on public.apps
    for insert with check (true);

drop policy if exists "ratings public read" on public.ratings;
create policy "ratings public read" on public.ratings
    for select using (true);

drop policy if exists "ratings anon insert" on public.ratings;
create policy "ratings anon insert" on public.ratings
    for insert with check (true);

-- ---------- Storage notes (do this in Dashboard -> Storage) ----------
-- 1. Create a PUBLIC bucket named: app-files
-- 2. Suggested folders inside it:
--      apks/         -> downloadable .apk files; put the file's public URL in apps.download_url
--      icons/        -> app icons;        put the public URL in apps.icon_url
--      screenshots/  -> screenshots;      put the public URLs in apps.screenshot_urls
-- 3. Public URL format:
--      https://<PROJECT_REF>.supabase.co/storage/v1/object/public/app-files/apks/my-app.apk
-- 4. Storage policies: allow public SELECT (read) on bucket 'app-files';
--    allow INSERT only for uploads you trust (start with dashboard-only uploads,
--    i.e. no anon insert policy, and upload APKs yourself from the dashboard).
-- 5. Note: hosting APKs for direct download requires users to allow
--    "install from unknown sources" on their phones — that is normal for
--    third-party stores, and Google Play itself cannot be replaced this way.

-- ---------- Example seed (Mohamed's games — fill real URLs when ready) ----------
insert into public.apps (name, developer, category, description, version, featured, rating, ratings_count, downloads)
values
  ('لعبة حياة ميكروباص', 'Mohamed', 'simulation',
   'محاكاة واقعية لحياة سواق ميكروباص في القاهرة. الهدف: 20,000 جنيه في 20 يوم.', '1.2.0', true, 4.8, 12, 150),
  ('من الصفر في القاهرة', 'Mohamed', 'simulation',
   'لعبة حياة ثلاثية الأبعاد لشاب يبدأ من الصفر في القاهرة ويبني مشروعه.', '1.3.0', true, 4.9, 9, 120)
on conflict do nothing;
