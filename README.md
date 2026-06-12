# TrueSkill HRMS — Android App

Jetpack Compose (Material 3) employee app built with **Clean Architecture + MVVM** and **Hilt** dependency injection. Networking via Retrofit/OkHttp + Kotlinx Serialization; auth tokens persisted in DataStore with automatic refresh on 401.

## Architecture
Single Gradle module, organized by Clean Architecture layers within each feature package:

```
com.trueskill.hrms
├── core
│   ├── common        Resource, DispatcherProvider, PasswordPolicy/Validators
│   ├── network       ApiEnvelope, safeApiCall, AuthInterceptor, TokenAuthenticator
│   ├── datastore     SessionManager (tokens/session)
│   ├── ui/theme      Colors, Type, Theme (brand palette from the designs)
│   ├── ui/components  PrimaryButton, AppTextField, StatusChip, QuickActionTile
│   └── navigation    Screen routes, AppNavGraph, RootViewModel
├── di                AppModule, NetworkModule, RepositoryModule (Hilt)
└── feature
    ├── auth          data / domain / presentation  (login, register, verify, change & forgot password)
    ├── dashboard     presentation (rich home: greeting, quick actions, attendance, leave balance, tasks)
    ├── profile       data / domain / presentation
    ├── leave         data / domain / presentation  (Applied / Approved / Rejected tabs)
    ├── documents     presentation (Aadhar / PAN / Bank / Qualification upload)
    └── placeholder   generic screen for modules arriving in later phases
```

Each feature: **data** (DTOs, Retrofit API, RepositoryImpl, mappers) → **domain** (models, Repository interface, UseCases) → **presentation** (ViewModel with `StateFlow` UiState + Compose screen). ViewModels never touch Retrofit directly; UseCases return `Resource<T>`.

## What's wired now (Phases 3 + 4 — full app)
Every screen is implemented against the live backend:
- **Auth:** login (Employee ID or email), register → "Thank You for Registering", forgot password, change password (live password-rule checks). Session persistence + auto token refresh.
- **Dashboard:** real greeting/profile, today's attendance, leave balances, and tasks pulled from the API.
- **Profile:** view + inline edit (name/phone/address/pincode).
- **Leave:** Applied/Approved/Rejected tabs, leave balance chips, and an apply-leave form.
- **Attendance:** today's status, check-in/check-out, and history.
- **Tasks:** list with tap-to-cycle status (Not done → In progress → Completed).
- **Salary Slips:** list with decrypted gross/deductions/net.
- **Tour & Advance:** list + apply (FAB form).
- **Documents:** Aadhar/PAN/Bank/Qualification upload screen.
- **Notices & Notifications:** tabbed, with mark-as-read.

## Requirements
- Android Studio (Ladybug or newer) — easiest, provides the Gradle wrapper automatically.
- JDK 17, Android SDK 34, min SDK 24.

## Run
1. Start the backend (`../backend`, `npm run dev`).
2. Open the `android/` folder in Android Studio and let it sync (downloads Gradle + dependencies).
   - If building from CLI, first generate the wrapper jar once: `gradle wrapper` (requires a local Gradle), then `./gradlew :app:assembleDebug`.
3. Run on an **emulator** — `BASE_URL` for debug is `http://10.0.2.2:4000/api/v1/`, which maps to your machine's `localhost`.
   - For a physical device, change the debug `BASE_URL` in `app/build.gradle.kts` to your machine's LAN IP, or use HTTPS.

## Config
- API base URL is a `BuildConfig.BASE_URL` field per build type (`app/build.gradle.kts`). Release points at `https://api.trueskill.com/api/v1/`.
- Cleartext HTTP is allowed only for `10.0.2.2`/`localhost` via `res/xml/network_security_config.xml`; everything else requires HTTPS.

## Tests
Pure-JVM unit tests (no device needed): `./gradlew :app:testDebugUnitTest`
- `PasswordPolicyTest` — password rules + email validation
- `LoginUseCaseTest` — use-case validation/delegation with a fake repository

## Tech
Compose BOM, Material 3, Navigation-Compose, Hilt (KSP), Retrofit 2 + OkHttp + Kotlinx Serialization, Coroutines/Flow, DataStore, Coil.

See `../PLAN.md` for the full multi-client architecture and roadmap.
