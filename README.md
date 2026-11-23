# Movie Ku — Movies & TV Shows on Android

[![CI](https://github.com/anangkur/movie-ku/actions/workflows/ci.yml/badge.svg)](https://github.com/anangkur/movie-ku/actions/workflows/ci.yml)
![Platform](https://img.shields.io/badge/platform-Android-green)
![Kotlin](https://img.shields.io/badge/kotlin-2.4.21-purple)
![License](https://img.shields.io/badge/license-MIT-blue)

<p align="center">
  <img src="app/src/main/res/drawable/ic_movie_active_512.png" alt="Movie Ku icon" width="100" height="100">
</p>

Movie Ku is an Android app for browsing **popular, now-playing and top-rated movies** and **TV shows**
from [The Movie Database (TMDB)](https://www.themoviedb.org/), searching both catalogues, and keeping
a list of **favourites that works offline**. It also shows a daily reminder and a new-release
reminder, ships a home-screen widget with the newest titles, and exposes its favourites through a
content provider so a separate consumer app can read them.

## Why it exists

The project started as the final submission for Dicoding's *Belajar Fundamental Aplikasi Android*
course and has since been kept as a small, readable reference app: one module, hand-written
dependency injection, no annotation-processing framework beyond Room, and plain `LiveData` state, so
every layer stays visible while you read it. It is published in the hope that it is useful as a
worked example — and as a real app you can install and use.

## Features

- **Movies** — a carousel of popular titles plus now-playing and top-rated sections.
- **TV shows** — popular, on-the-air and top-rated sections.
- **Detail screen** — synopsis, release date, rating, original language, poster and backdrops.
- **Search** — one screen, switchable between movies and TV shows.
- **Favourites** — saved in a local Room database, readable while offline.
- **Reminders** — daily reminder and new-release reminder, each switchable in Notification Setting;
  delivered through `AlarmManager` and a notification channel.
- **Home-screen widget** — a stack widget listing the newest favourites.
- **Shared favourites** — a `ContentProvider` (`com.anangkur.movieku.provider`) for
  [Movie Ku Consumer](https://github.com/anangkur/Movie-Ku-Consumer).
- **Push** — Firebase Cloud Messaging, enabled when you supply your own Firebase configuration.

## Screenshots

| Splash | Movies | TV shows |
|---|---|---|
| <img src="app/src/main/res/drawable/splash.png" width="180"> | <img src="app/src/main/res/drawable/movie.png" width="180"> | <img src="app/src/main/res/drawable/tv.png" width="180"> |

| Detail | Search | Favourites |
|---|---|---|
| <img src="app/src/main/res/drawable/detail.png" width="180"> | <img src="app/src/main/res/drawable/search.png" width="180"> | <img src="app/src/main/res/drawable/favorite.png" width="180"> |

## Requirements

| Tool | Version | Notes |
|---|---|---|
| JDK | 17 | The build runs on and targets Java 17. |
| Android SDK | Platform 37 (`compileSdk 37`, minor 2) | `targetSdk` is 37 as well. |
| Android device/emulator | API 24+ | `minSdk` is 24. |
| Android Studio | current stable | Optional, but the simplest way to get the SDK. |

Use the Gradle wrapper (`./gradlew`); do not install Gradle separately.

## Installation

Movie Ku is distributed as source. There is no Play Store listing to install from right now.

```bash
git clone https://github.com/anangkur/movie-ku.git
cd movie-ku
cp local.properties.example local.properties   # then fill in the two values below
./gradlew :app:installDebug                    # or open the project in Android Studio and Run
```

### Configuration

Two values are machine-specific and are **never committed**:

| Key | Where it goes | Required? | What it is |
|---|---|---|---|
| `sdk.dir` | `local.properties` | yes for command-line builds | Path to your Android SDK. Android Studio writes it for you. |
| `TMDB_API_KEY` | `local.properties`, `-PTMDB_API_KEY=…`, or the `TMDB_API_KEY` environment variable | **yes** | Your own TMDB API key from <https://www.themoviedb.org/settings/api>. The build stops with an explanatory error when it is missing, because the app cannot show any data without it. |
| Firebase config | `app/google-services.json` | no | Your own Firebase project's Android config. Copy `app/google-services.json.example` as a starting point. Without the file the Firebase plugin is skipped and the build still succeeds, but push notifications do not work. |

The build reads `TMDB_API_KEY` in this order: `-PTMDB_API_KEY`, `local.properties`, then the
environment. It is injected into `BuildConfig.apiKey`; it is never hardcoded in source.

Endpoints and image hosts are also `BuildConfig` constants defined in `app/build.gradle`:

| Field | Value |
|---|---|
| `baseUrl` | `https://api.themoviedb.org/3/` |
| `baseImageUrl` | `https://image.tmdb.org/t/p/original` |
| `baseImageW300Url` | `https://image.tmdb.org/t/p/w300` |
| `movieUrl`, `tvUrl` | `movie`, `tv` (path segments) |
| `popularUrl`, `nowPlayingUrl`, `topRatedUrl`, `onTheAirUrl` | `popular`, `now_playing`, `top_rated`, `on_the_air` |

## Usage

1. Launches straight into the **Movies** tab; switch to **TV shows** with the bottom tabs.
2. Pull down to refresh a section, tap a poster to open the **detail** screen.
3. Tap the heart to save a title to **Favourites** — it stays available offline.
4. The toolbar search icon opens **Search**; the segmented control switches between movies and TV.
5. The overflow menu holds **Favourites**, **Notification Setting** and **Change Language**
   (English and Indonesian).
6. **Notification Setting** toggles the daily reminder (07:00) and the new-release reminder (08:00).
7. Add the **Movie Ku** widget from the launcher's widget picker to see the newest favourites.

## Project structure

Single Gradle module, `:app`, package `com.anangkur.movieku`:

```
app/src/main/java/com/anangkur/movieku/
├── data/                 # data layer
│   ├── DataSource.kt     # the contract every data source and the repository implement
│   ├── Repository.kt     # routes each call to the local or the remote source
│   ├── Injection.kt      # manual dependency injection (Retrofit, OkHttp, data sources)
│   ├── ViewModelFactory.kt
│   ├── MovieProvider.kt  # ContentProvider for the consumer app
│   ├── local/            # LocalDataSource, SharedPreferences, Room (ResultDao, ResultDatabase)
│   ├── remote/           # ApiService (Retrofit interface), RemoteDataSource
│   └── model/            # Result, Response, Dates — the TMDB DTOs
├── feature/              # one package per screen
│   ├── splash/           # Compose splash screen
│   ├── main/             # home: movie/ and tv/ fragments, adapters, MainViewModel
│   ├── detail/           # detail screens and DetailViewModel
│   ├── favourite/        # favourite list, movie/ and tv/ fragments
│   ├── search/           # search screen, movie/ and tv/ fragments
│   ├── notificationSetting/
│   └── custom/           # shared tab adapters and image slider
├── notification/         # AlarmReceiver, MessagingService, NotificationHelper
├── widget/               # stack widget service and RemoteViews factory
└── utils/                # Const, Utils, blur helpers, Coil painters, image loading widgets
```

### Architecture

- **Unidirectional, callback-based.** Activities and Fragments hold a `ViewModel`; the ViewModel
  exposes `LiveData` state (`data`, `showProgress`, `showError`) and calls the repository with a
  callback. There is no coroutine flow in the UI layer, by design.
- **One repository, two sources.** `Repository` implements the same `DataSource` interface as
  `LocalDataSource` (Room + SharedPreferences) and `RemoteDataSource` (Retrofit), and decides which
  one a call belongs to. ViewModels depend on `Repository` only, which is what makes them unit
  testable with a mock.
- **Manual injection.** `Injection` builds the Retrofit client, the OkHttp stack and the data
  sources; `ViewModelFactory` wires them into ViewModels. No DI framework.
- **UI.** XML layouts + ViewBinding for every screen, with a small Compose surface (splash screen and
  the Coil-based image loading widgets in `utils/imageloading/`).
- **Storage.** Room stores favourites (`ResultDatabase`, version 1), SharedPreferences stores the
  language, alarm state and FCM token.
- **Build variants.** `debug` adds Chucker and OkHttp body logging; `release` uses the Chucker no-op
  artifact so no traffic recorder ships.

## Local setup and build

```bash
cp local.properties.example local.properties     # set sdk.dir and TMDB_API_KEY
./gradlew :app:assembleDebug                     # debug APK
./gradlew :app:installDebug                      # install on a connected device/emulator
./gradlew :app:testDebugUnitTest                 # JVM unit tests
./gradlew lint                                   # Android lint — must report 0 errors
./gradlew :app:assembleRelease                   # release build (unsigned; no keystore required)
```

A cold build takes about 6–10 minutes (it downloads Gradle, AGP and the dependency graph) and needs a
network connection; later builds are much faster. Lint is a separate task — `assembleDebug` does not
run it.

## Debugging

- **Logcat** — filter to the app process:
  `adb logcat --pid=$(adb shell pidof -s com.anangkur.movieku)`.
- **Network** — open the Chucker notification in a debug build to inspect every request and response,
  including the TMDB calls and their payloads. Release builds have no recorder.
- **Layouts** — every screen is XML + ViewBinding; use Android Studio's Layout Inspector. The splash
  screen and the image-loading widgets are Compose, so use the Compose inspector there.
- **Database** — favourites live in the Room database `DATABASE_RESULT`; use App Inspection →
  Database Inspector against a debug build.
- **Reminders** — `adb shell dumpsys alarm | grep com.anangkur.movieku` shows the scheduled alarms;
  the daily alarm is 07:00 and the new-release alarm 08:00.
- **Push** — send a test message from the Firebase console. Without `app/google-services.json` the
  Google Services plugin is skipped, `FirebaseMessaging` is not registered, and push silently does
  nothing — that is the usual cause of "notifications never arrive".
- **Empty lists** — an invalid or unset `TMDB_API_KEY` shows the error state in each section; check
  the key before chasing the network layer.

## Contributing

Issues and pull requests are welcome. Read [CONTRIBUTING.md](CONTRIBUTING.md) first: it covers the
setup, the trunk-based branching model (branch from `master`, short-lived branches, squash merge),
the Conventional Commits convention for commit and PR titles, and the review checklist. Bug reports
and feature requests have templates under `.github/ISSUE_TEMPLATE/`.

## Security

Please report vulnerabilities privately — see [SECURITY.md](SECURITY.md). Do not open a public issue
for a security problem, and never paste API keys or Firebase configuration into an issue.

## Third-party notices

- This product uses the **TMDB API** but is not endorsed or certified by TMDB. Movie and TV metadata,
  posters and backdrops are supplied by TMDB at runtime.
- The app bundles the **Comfortaa** font (SIL Open Font License 1.1) and Material Design icons
  (Apache 2.0). The full attribution is in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).

## License

MIT — see [LICENSE](LICENSE). By contributing you agree that your contributions are licensed under
the same terms.
