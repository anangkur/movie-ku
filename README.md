# Movie Ku — Movies & TV Shows on Android

[![CI](https://github.com/anangkur/movie-ku/actions/workflows/ci.yml/badge.svg)](https://github.com/anangkur/movie-ku/actions/workflows/ci.yml)
![Platform](https://img.shields.io/badge/platform-Android-green)
![Kotlin](https://img.shields.io/badge/kotlin-2.4.21-purple)
![License](https://img.shields.io/badge/license-MIT-blue)

<p align="center">
  <img src="app/src/main/res/drawable/ic_movie_active_512.png" alt="Movie Ku icon" width="100" height="100">
</p>

## What it is

Movie Ku is an Android app for browsing **popular, now-playing and top-rated movies** and **TV shows**
from [The Movie Database (TMDB)](https://www.themoviedb.org/), searching both catalogues, and keeping
a list of **favourites that works offline**. It also shows a daily reminder and a new-release
reminder, ships a home-screen widget with the newest titles, and exposes its favourites through a
content provider so a separate consumer app can read them.

## Why it exists

The project started as the final submission for Dicoding's *Belajar Fundamental Aplikasi Android*
course and has since been kept as a small, readable reference app: one module, hand-written
dependency injection, no annotation processor beyond Room's KSP, and plain `LiveData` state, so every
layer stays visible while you read it. It is for two readers: someone who wants a working movie and
TV browser on their phone, and an Android developer looking for a complete but small app to learn the
`ViewModel` → `Repository` → data source shape from.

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

## How to install

Two routes exist. **Source build** is the one that gives you the current app; the **published
release** is old and ships an App Bundle, not an installable APK.

### Build from source (recommended)

You need JDK 17, the Android SDK (see [Requirements](#requirements)) and a free TMDB API key
(<https://www.themoviedb.org/settings/api>) — without the key the build refuses to run, see
[Configuration](#configuration).

```bash
git clone https://github.com/anangkur/movie-ku.git
cd movie-ku
cp local.properties.example local.properties   # then fill in sdk.dir and TMDB_API_KEY
./gradlew :app:installDebug                    # or open the project in Android Studio and Run
```

### Install a published release

The [releases page](https://github.com/anangkur/movie-ku/releases) carries `1.1.1`, which predates
the current toolchain and contains only `app-release.aab` — an Android App Bundle, which a device
cannot install directly (it needs `bundletool`). There is no signed APK to download and no Play
Store listing, so building from source is the supported route.

## Configuration

Two files are machine-specific and are **never committed**:

| Key | Where it goes | Required? | What it is |
|---|---|---|---|
| `sdk.dir` | `local.properties` | yes for command-line builds | Path to your Android SDK. Android Studio writes it for you. |
| `TMDB_API_KEY` | `local.properties`, `-PTMDB_API_KEY=…`, or the `TMDB_API_KEY` environment variable | **yes** | Your own TMDB API key from <https://www.themoviedb.org/settings/api>. The build stops with an explanatory error when it is missing, because the app cannot show any data without it. |
| Firebase config | `app/google-services.json` | no | Your own Firebase project's Android config. Copy `app/google-services.json.example` as a starting point. Without the file the Firebase plugin is skipped and the build still succeeds, but push notifications do not work. |

The build reads `TMDB_API_KEY` in this order: `-PTMDB_API_KEY`, `local.properties`, then the
environment. It is injected into `BuildConfig.apiKey`; it is never hardcoded in source. The check
runs while `app/build.gradle` is configured, so **every** task fails without the key —
`./gradlew tasks` included — with a message naming the three places to set it.

Endpoints and image hosts are also `BuildConfig` constants defined in `app/build.gradle`:

| Field | Value |
|---|---|
| `baseUrl` | `https://api.themoviedb.org/3/` |
| `baseImageUrl` | `https://image.tmdb.org/t/p/original` |
| `baseImageW300Url` | `https://image.tmdb.org/t/p/w300` |
| `movieUrl`, `tvUrl` | `movie`, `tv` (path segments) |
| `popularUrl`, `nowPlayingUrl`, `topRatedUrl`, `onTheAirUrl` | `popular`, `now_playing`, `top_rated`, `on_the_air` |

## How to use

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

## Architecture

Requests flow one way: Activity/Fragment → `ViewModel` (holds `LiveData` state and calls back) →
`Repository` → `LocalDataSource` (Room + SharedPreferences) or `RemoteDataSource` (Retrofit →
TMDB). `Repository` implements the same `DataSource` interface as its two sources and forwards each
call to exactly one of them; ViewModels depend on `Repository` alone, which is what makes them
mockable in JVM tests. `Injection` and `ViewModelFactory` wire the graph by hand — no DI framework.

Layer-by-layer detail, storage, build variants and the known deviations are in
[docs/engineering/architecture.md](docs/engineering/architecture.md).

## Local setup

A fresh clone needs three things, all documented above: the toolchain in
[Requirements](#requirements), the clone-and-run block in [How to install](#how-to-install), and the
files in [Configuration](#configuration) — `local.properties` with `sdk.dir` and `TMDB_API_KEY`, plus
`app/google-services.json` only if you want push. Nothing else is required: the wrapper fetches Gradle
and the dependency graph itself.

The rest — unit tests, lint, the release build, cold-build timings and the per-file setup detail —
is in [CONTRIBUTING.md → Setup](CONTRIBUTING.md#setup) and
[CONTRIBUTING.md → Build and test](CONTRIBUTING.md#build-and-test).

## How to debug

- **Logcat** — `adb logcat --pid=$(adb shell pidof -s com.anangkur.movieku)`.
- **Network** — open the Chucker notification in a debug build to read every request and response,
  TMDB calls and payloads included. Release builds ship the Chucker no-op artifact, so no traffic is
  recorded there.
- **Empty lists** — an invalid or unset `TMDB_API_KEY` shows the error state in each section; check
  the key before chasing the network layer.
- **Without a device** — the ViewModel tests under `app/src/test/` run on the JVM
  (`./gradlew :app:testDebugUnitTest`) against a mocked `Repository`, so a screen's state logic can
  be exercised with no emulator.

Layout Inspector, the Room Database Inspector, the alarm dump and the Firebase push check are in
[CONTRIBUTING.md](CONTRIBUTING.md#debugging).

## How to contribute

- **Create an issue** — bug reports and feature requests have templates in
  `.github/ISSUE_TEMPLATE/` (`bug_report.yml`, `feature_request.yml`). Report vulnerabilities
  privately instead, per [SECURITY.md](SECURITY.md).
- **Create a pull request** — open it against `master` with the change and say how you verified it.
- **Branching is trunk-based** — `master` is the trunk and always builds; branches are short-lived,
  rebased on `master` instead of merged back, and deleted after the squash merge.

[CONTRIBUTING.md](CONTRIBUTING.md) carries the detail: setup, build, test and debug steps, the
Conventional Commits rule for commit and PR titles, and the pull request checklist.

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
