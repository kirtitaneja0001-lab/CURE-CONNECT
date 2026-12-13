# Cure Connect API (reference backend)

Zero-dependency Node.js (>= 20) server that the Android app talks to. Data lives in a JSON file
(`data/db.json`, created from `seed.js` on first run), which is fine for development; swap
`store.js` for a real database before production.

```bash
cd backend
npm test          # 8 tests, no install needed
npm start         # http://localhost:3000   (PORT=4000 npm start to change)
```

| Env var    | Purpose                                                              |
|------------|----------------------------------------------------------------------|
| `PORT`     | Listen port (default `3000`)                                         |
| `DB_FILE`  | Path of the JSON database (default `backend/data/db.json`)          |
| `API_TOKEN`| If set, every endpoint except `/api/health` requires `Authorization: Bearer <token>` |
| `UNOROUTER_API_KEY` | Backend-only UnoRouter credential; never place it in the Android app |
| `UNOROUTER_BASE_URL` | UnoRouter API base URL (default `https://api.unorouter.com/v1`) |
| `UNOROUTER_MODEL` | Text model identifier; recommended free model: `gpt-oss-120b:free` |
| `UNOROUTER_TIMEOUT_MS` | UnoRouter request timeout in milliseconds (default `8000`) |

## Endpoints

| Method & path                      | Body                                   | Returns |
|------------------------------------|----------------------------------------|---------|
| `GET /api/health`                  |                                        | `{status:"ok"}` |
| `GET /api/hospitals`               |                                        | `Hospital[]` |
| `GET /api/doctors`                 |                                        | `Doctor[]` |
| `PUT /api/doctors/:id/follow`      | `{followed: boolean}`                  | `Doctor` |
| `GET /api/recovery-plan`           |                                        | `RecoveryPlan` |
| `PUT /api/medications/:id`         | `{isTaken: boolean}`                   | `MedicationItem` |
| `PUT /api/activities/:id`          | `{isCompleted: boolean}`               | `ActivityChecklistItem` |
| `GET /api/profile`                 |                                        | `UserProfile` |
| `PUT /api/profile`                 | `UserProfile`                          | `UserProfile` |
| `POST /api/triage/assess`          | `{query: string}`                      | `TriageAssessment` |
| `POST /api/pre-arrival-alerts`     | `{hospitalId, doctorId?}`              | `201 {id, hospitalId, doctorId, stage, bay}` |
| `GET /api/pre-arrival-alerts/:id`  |                                        | same; `stage` advances `SENT → ACKNOWLEDGED → BAY_ASSIGNED` |
| `PUT /api/consultations/:id`       | `{doctorId, durationSeconds, summary}` | `PostCallSummary` (idempotent; `:id` is a client UUID) |
| `GET /api/consultations`           |                                        | `PostCallSummary[]` |

JSON field names are exactly the Kotlin property names in
`app/src/main/java/com/example/model/CareModels.kt`. Errors are `{ "error": "message" }`.

## Running with the app

* **Emulator:** nothing to configure. The app defaults to `http://10.0.2.2:3000/`.
* **Physical device (USB):** `adb reverse tcp:3000 tcp:3000`, then build with
  `API_BASE_URL=http://localhost:3000/`.
* **Deployed server:** use an `https://` URL (cleartext is only allowed for `10.0.2.2`/`localhost`).

`API_TOKEN` is a development convenience only: anything compiled into an APK can be extracted. For
real patient data use per-user authentication (e.g. OAuth/OIDC or Firebase Auth) and server-side
authorization.

## UnoRouter setup

Copy the root `.env.example` to a local, uncommitted `.env`, or set these variables in the server
process environment. Node does not automatically load `.env` in this project; either export the
variables before `npm start`, or use a Node version that supports `node --env-file` when launching
the server directly. Use `gpt-oss-120b:free` for the hackathon demo. It is a currently catalogued
free text/chat model with UnoRouter's OpenAI-compatible endpoint type. `absolutereality:free` is
exposed through `aihorde`, so it cannot answer this request through `/v1/chat/completions`. If the
key or model is missing, the existing rule-based triage result is returned.

The backend sends the symptom query to UnoRouter's OpenAI-compatible `/chat/completions` endpoint.
UnoRouter is never called directly by Android. Emergency red flags are evaluated by the existing
local/backend rules first and always take priority. UnoRouter errors (including 401/403/429/5xx),
timeouts, provider errors, invalid JSON, or invalid triage fields fall back to the existing
rule-based assessment.

Do not commit `.env` or log `UNOROUTER_API_KEY`.

## Vercel deployment

Set the Vercel project root to `backend/`. The included `vercel.json` and `api/index.js` expose the
same routes, including `POST /api/triage/assess`. Configure the backend environment variables for
the Production environment before deploying.
