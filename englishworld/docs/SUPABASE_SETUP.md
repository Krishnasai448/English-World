# Optional Supabase Cloud Sync Setup & Future Web Reuse

EnglishWorld runs 100% locally using Room and DataStore without requiring Supabase. When you want optional cross-device sync or a future React/Next.js web app:

1. Create a free project at Supabase.
2. Open the SQL Editor and run `backend/migrations/001_initial_schema.sql`.
3. Run `backend/policies/rls_policies.sql` to enforce per-user Row-Level Security.
4. Enable Email/Password or Google Auth in Authentication settings.
5. Never place the Supabase `service_role` key inside an Android APK or web client.

## Reusing for a Future Web Version
- Copy the JSON packs from `app/src/main/assets/content/` directly into your web app's `public/content/` folder.
- Reuse the same PostgreSQL tables (`profiles`, `lesson_progress`, `vocabulary_progress`, `saved_sentences`, `achievements`, `daily_missions`, `learning_streaks`).
