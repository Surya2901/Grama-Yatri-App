# AI Integration

The app uses the `EtaAdvisor` interface so AI is cleanly separated from UI and data sync.

## Modes

- `GeminiEtaAdvisor`: Uses Gemini REST `generateContent` with `GEMINI_API_KEY`.
- `HeuristicEtaAdvisor`: Local fallback that produces route advice and alert formatting without network access.

## AI tasks

- Convert ETA, confidence, user need, and alerts into one practical action brief.
- Rewrite raw passenger alert text into a short, clear public alert.
- Avoid invented schedules, fares, or official guarantees.

Default model in `app/build.gradle.kts`: `gemini-2.5-flash-lite`.
