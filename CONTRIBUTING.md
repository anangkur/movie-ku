# Contributing to Movie Ku

Thanks for taking the time to contribute. This document covers what you need to build the app, how
to get a change merged, and what a reviewer will look for.

By participating you agree to follow our [Code of Conduct](CODE_OF_CONDUCT.md).

## Ways to contribute

- **Report a bug** — open an issue with the bug template. Include the Android version, device, and
  the exact steps that reproduce it.
- **Propose a feature** — open an issue with the feature template before writing code, so scope is
  agreed first.
- **Send a pull request** — fixes and small improvements are welcome without a prior issue.
- **Report a vulnerability** — do **not** open a public issue. Follow [SECURITY.md](SECURITY.md).

## Setup

### Requirements

| Tool | Version | Notes |
|---|---|---|
| JDK | 17 | The build runs on and targets Java 17. |
| Android Studio | current stable, with Android SDK Platform 37 and build-tools 36 | Optional, but the easiest way to get the SDK. |
| Gradle | use the wrapper (`./gradlew`) | Do not install Gradle yourself. |
| Android device or emulator | API 24+ | `minSdk` is 24. |

### Configure your machine

Two files are machine-specific and are **never committed**:

1. `local.properties` (gitignored) — copy the example, then set the SDK path and your keys:

   ```bash
   cp local.properties.example local.properties
   ```

   ```properties
   sdk.dir=/Users/you/Library/Android/sdk
   TMDB_API_KEY=your-key-here
   ```

   `TMDB_API_KEY` is **required**: the build stops with an explanatory error without it. Get a free
   key at <https://www.themoviedb.org/settings/api>. It can also be passed as
   `-PTMDB_API_KEY=…` or exported as the `TMDB_API_KEY` environment variable.

2. `app/google-services.json` (gitignored) — your own Firebase project's Android config, only needed
   for push notifications. Copy `app/google-services.json.example` and fill in your project's
   values. Without the file the Google Services plugin is skipped and the build still succeeds, but
   Firebase Cloud Messaging does nothing at runtime.

### Build and test

```bash
./gradlew :app:assembleDebug      # debug APK
./gradlew :app:installDebug       # install on a connected device/emulator
./gradlew :app:testDebugUnitTest  # JVM unit tests
./gradlew lint                    # Android lint — must report 0 errors
./gradlew :app:assembleRelease    # release build (unsigned)
```

`assembleDebug` does not run lint; CI runs lint, unit tests and a release build as separate steps.
A cold build takes 6–10 minutes and needs a network connection.

### Debugging

- **Logcat** — `adb logcat --pid=$(adb shell pidof -s com.anangkur.movieku)`.
- **Network** — debug builds install Chucker and an OkHttp body logger; open the Chucker notification
  to read every TMDB request and response. Release builds use the Chucker no-op artifact.
- **Layouts** — XML + ViewBinding everywhere except the Compose splash screen and the image-loading
  widgets in `utils/imageloading/`; use the matching inspector in Android Studio.
- **Database** — favourites live in the Room database `DATABASE_RESULT`; use App Inspection →
  Database Inspector on a debug build.
- **Reminders** — `adb shell dumpsys alarm | grep com.anangkur.movieku`; alarms are scheduled at
  07:00 (daily) and 08:00 (new release) through `AlarmReceiver`.
- **Empty lists** — check `TMDB_API_KEY` first; a missing or rejected key surfaces as the error state
  in each section, not as an exception.

## Branching model — trunk-based

`master` is the trunk and must always build and pass CI.

1. Branch from `master` and keep the branch short-lived (days, not weeks).
2. Rebase on `master` rather than merging it back in — a linear history keeps review readable.
3. Open a pull request early; a draft PR is fine while the work is in progress.
4. Merge with a squash merge once CI is green and a maintainer approved. The PR title becomes the
   commit message, so it must follow the convention below.
5. Delete the branch after merging.

Branch naming: `<type>/<short-topic>`, e.g. `fix/widget-empty-state`, `feat/tv-air-date`,
`docs/readme-rewrite`.

## Commit and PR titles — Conventional Commits

Commit messages and PR titles follow [Conventional Commits](https://www.conventionalcommits.org/):

```
<type>(<optional scope>): <subject in the imperative mood>
```

| Type | Use for |
|---|---|
| `feat` | a user-visible feature |
| `fix` | a bug fix |
| `docs` | documentation only |
| `refactor` | behaviour-preserving restructure |
| `test` | tests only |
| `build` / `ci` | Gradle, dependencies, workflows |
| `chore` | maintenance with no production effect |

Scopes match the area: `data`, `feature`, `main`, `detail`, `search`, `favourite`, `widget`,
`notification`, `build`, `ci`, `docs`.

Example: `fix(widget): show the empty state when no favourite exists`.

## Pull request checklist

Before you request review, confirm:

- [ ] The change is one logical unit and stays inside its stated scope.
- [ ] Layer boundaries hold: screens talk to a `ViewModel`, a `ViewModel` talks to `Repository`,
      and only `Repository` decides between `LocalDataSource` and `RemoteDataSource`.
- [ ] `./gradlew :app:assembleDebug` and `./gradlew :app:testDebugUnitTest` pass locally.
- [ ] `./gradlew lint` reports no **errors** (warnings are triaged, not required to be zero).
- [ ] New code that holds logic has a unit test under `app/src/test/`.
- [ ] No secrets, `google-services.json`, keystores, or built artifacts are staged
      (`git status` before you commit).
- [ ] `README.md` is updated if behaviour, setup or configuration changed.
- [ ] The PR description says what changed and how you verified it.

CI runs `lint`, unit tests and a release build on every pull request; a red CI run is not reviewable.

## License

By contributing you agree that your contributions are licensed under the [MIT License](LICENSE).
