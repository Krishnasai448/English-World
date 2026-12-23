-- EnglishWorld Optional Cloud Sync Schema (Supabase / PostgreSQL)
-- Local Room database remains the primary offline source of truth.
-- Never store raw microphone recordings in this database.

create extension if not exists "pgcrypto";

create table if not exists public.profiles (
  id uuid primary key references auth.users(id) on delete cascade,
  display_name text not null default 'Learner',
  total_xp integer not null default 0 check (total_xp >= 0),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table if not exists public.learning_preferences (
  user_id uuid primary key references public.profiles(id) on delete cascade,
  language_code text not null default 'te' check (language_code in ('te', 'ta', 'hi', 'en')),
  learning_level text not null default 'Absolute Beginner',
  learning_goal text not null default 'Daily conversations',
  daily_goal_minutes integer not null default 10 check (daily_goal_minutes between 5 and 60),
  updated_at timestamptz not null default now()
);

create table if not exists public.lesson_progress (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references public.profiles(id) on delete cascade,
  lesson_id text not null,
  destination_id text not null,
  score integer not null default 0,
  best_score integer not null default 0,
  completed boolean not null default false,
  attempts integer not null default 1,
  updated_at timestamptz not null default now(),
  unique(user_id, lesson_id)
);

create table if not exists public.game_results (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references public.profiles(id) on delete cascade,
  game_type text not null,
  score integer not null default 0,
  total_questions integer not null default 0,
  xp_awarded integer not null default 0,
  played_at timestamptz not null default now()
);

create table if not exists public.vocabulary_progress (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references public.profiles(id) on delete cascade,
  word_id text not null,
  mastery_level integer not null default 0 check (mastery_level between 0 and 5),
  correct_count integer not null default 0,
  wrong_count integer not null default 0,
  is_saved boolean not null default false,
  next_review_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  unique(user_id, word_id)
);

create table if not exists public.speaking_attempts_metadata (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references public.profiles(id) on delete cascade,
  target_text text not null,
  feedback_category text not null,
  created_at timestamptz not null default now()
);

create table if not exists public.saved_sentences (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references public.profiles(id) on delete cascade,
  sentence_key text not null,
  english text not null,
  regional_language text not null check (regional_language in ('te', 'ta', 'hi', 'en')),
  regional_text text not null,
  saved_at timestamptz not null default now(),
  unique(user_id, sentence_key)
);

create table if not exists public.achievements (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references public.profiles(id) on delete cascade,
  achievement_id text not null,
  unlocked_at timestamptz not null default now(),
  unique(user_id, achievement_id)
);

create table if not exists public.daily_missions (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references public.profiles(id) on delete cascade,
  mission_key text not null,
  date_iso date not null,
  progress_count integer not null default 0,
  completed boolean not null default false,
  unique(user_id, mission_key, date_iso)
);

create table if not exists public.learning_streaks (
  user_id uuid primary key references public.profiles(id) on delete cascade,
  streak_count integer not null default 0,
  last_active_date date not null default current_date
);

create index if not exists idx_lesson_progress_user on public.lesson_progress(user_id);
create index if not exists idx_vocab_progress_review on public.vocabulary_progress(user_id, next_review_at);
create index if not exists idx_game_results_user on public.game_results(user_id, played_at desc);
