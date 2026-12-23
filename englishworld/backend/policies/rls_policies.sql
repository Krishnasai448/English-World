-- EnglishWorld Row-Level Security (RLS) Policies
-- Ensures every authenticated learner can ONLY access their own data.

alter table public.profiles enable row level security;
alter table public.learning_preferences enable row level security;
alter table public.lesson_progress enable row level security;
alter table public.game_results enable row level security;
alter table public.vocabulary_progress enable row level security;
alter table public.speaking_attempts_metadata enable row level security;
alter table public.saved_sentences enable row level security;
alter table public.achievements enable row level security;
alter table public.daily_missions enable row level security;
alter table public.learning_streaks enable row level security;

create policy "Users manage own profile" on public.profiles
  for all using (auth.uid() = id) with check (auth.uid() = id);

create policy "Users manage own preferences" on public.learning_preferences
  for all using (auth.uid() = user_id) with check (auth.uid() = user_id);

create policy "Users manage own lesson progress" on public.lesson_progress
  for all using (auth.uid() = user_id) with check (auth.uid() = user_id);

create policy "Users manage own game results" on public.game_results
  for all using (auth.uid() = user_id) with check (auth.uid() = user_id);

create policy "Users manage own vocabulary progress" on public.vocabulary_progress
  for all using (auth.uid() = user_id) with check (auth.uid() = user_id);

create policy "Users manage own speaking metadata" on public.speaking_attempts_metadata
  for all using (auth.uid() = user_id) with check (auth.uid() = user_id);

create policy "Users manage own saved sentences" on public.saved_sentences
  for all using (auth.uid() = user_id) with check (auth.uid() = user_id);

create policy "Users manage own achievements" on public.achievements
  for all using (auth.uid() = user_id) with check (auth.uid() = user_id);

create policy "Users manage own daily missions" on public.daily_missions
  for all using (auth.uid() = user_id) with check (auth.uid() = user_id);

create policy "Users manage own streaks" on public.learning_streaks
  for all using (auth.uid() = user_id) with check (auth.uid() = user_id);
