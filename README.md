# CURE-CONNECT

<div align="center">
<img width="1200" height="475" alt="GHBanner" src="https://ai.google.dev/static/site-assets/images/share-ais-513315318.png" />
</div>

# Run and deploy your AI Studio app

This contains everything you need to run your app locally.

View your app in AI Studio: https://ai.studio/apps/ac241537-1f66-4b1e-a7f5-027769815a19

## Run Locally

**Prerequisites:**  [Android Studio](https://developer.android.com/studio)


1. Open Android Studio
2. Select **Open** and choose the directory containing this project
3. Allow Android Studio to fix any incompatibilities as it imports the project.
4. Create a file named `.env` in the project directory and set `GEMINI_API_KEY` in that file to your Gemini API key (see `.env.example` for an example)
5. Remove this line from the app's `build.gradle.kts` file: `signingConfig = signingConfigs.getByName("debugConfig")`
6. Run the app on an emulator or physical device
7. If you have already published your app in AI Studio, please [request upload key reset](https://support.google.com/googleplay/android-developer/answer/9842756#zippy=%2Crequest-an-upload-key-reset) in Google Play Console.

## Data layer: database + API

The app is **offline-first**:

```
Compose UI ─▶ CarePulseViewModel ─▶ CareRepository ─┬─▶ Room (SQLite)   ← single source of truth
                                                    └─▶ Retrofit API    ← refreshes Room, receives edits
```

* **Database (Room)** – `data/local/`: hospitals, doctors, recovery plan (medications, instructions,
  activities), user profile, triage chat history and completed tele-consults. Seeded from
  `DemoSeedData` on first launch so the app works with no network.
* **API (Retrofit + Moshi)** – `data/remote/CureConnectApi.kt`. Base URL comes from
  `BuildConfig.API_BASE_URL` (see `gradle.properties`).
* **Repository** – `data/CareRepository.kt`. Edits (follow a doctor, tick a medication, change plan,
  finish a call) are saved locally first, marked `pendingSync`, then pushed; failures are retried on
  the next `refresh()` (every time the app comes to the foreground).
* **Triage safety** – a red flag found by the on-device rules returns immediately and is never
  downgraded by the server; otherwise the server is tried for 3 s before falling back on-device.
* **Backend** – `backend/` is a runnable reference server (see `backend/README.md`).

Run it: `cd backend && npm start`, then run the app on an emulator.
