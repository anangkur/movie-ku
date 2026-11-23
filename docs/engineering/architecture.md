# Movie Ku — Architecture

**Status:** Active · **Module:** `:app` (Android) · **Updated:** see git history

This is the detailed technical reference for the Movie Ku codebase: how the layers fit, what each
package owns, where state is stored, and the deviations worth knowing before you change something.
The short version lives in [README.md](../../README.md#architecture); contribution steps live in
[CONTRIBUTING.md](../../CONTRIBUTING.md).

---

## 1. Overview

Movie Ku is a single-module Android app (`:app`, package `com.anangkur.movieku`) that reads the TMDB
catalogue over Retrofit, keeps favourites in Room, and adds two background surfaces: alarms for
reminders and Firebase Cloud Messaging for release notifications. The UI is XML + ViewBinding with
`LiveData` state; a small Compose surface exists on the splash screen and in the custom image
loading widgets.

## 2. Layers and data flow

```
Activity / Fragment          XML + ViewBinding, observes LiveData, implements the listener interfaces
        │  user action
        ▼
ViewModel                    holds data / showProgress / showError, calls Repository with a callback
        │
        ▼
Repository                   implements DataSource, forwards each call to exactly one source
        ├──────────────▶ LocalDataSource      Room (favourites), SharedPreferences (language, alarm state, FCM token)
        └──────────────▶ RemoteDataSource     Retrofit → ApiService → TMDB, plus Firebase messaging endpoints
```

Rules that hold across the codebase:

- **Unidirectional, callback-based.** Activities and Fragments own a `ViewModel`; the ViewModel
  exposes `LiveData` state (`data`, `showProgress`, `showError`) and calls the repository with a
  callback. The coroutine surface stops at `ApiService`'s `suspend` functions — the UI layer is
  `LiveData`, not Flow.
- **One repository, two sources.** `Repository` implements `DataSource` exactly as `LocalDataSource`
  and `RemoteDataSource` do, and every method forwards to one of them. ViewModels depend on
  `Repository` only, which is why `MainViewModelTest` can mock it.
- **Manual injection.** `Injection` builds the Retrofit client, the OkHttp stack and the data
  sources; `ViewModelFactory` wires them into ViewModels. No DI framework, so a new ViewModel needs
  an explicit factory entry.

## 3. Package ownership

| Package | Owns |
|---|---|
| `data/` | `DataSource` contract, `Repository`, `Injection` (Retrofit/OkHttp/sources), `ViewModelFactory`, `MovieProvider` (Cursor `ContentProvider` for the consumer app) |
| `data/local/` | `LocalDataSource`, `SharedPreferenceHelper`, Room: `ResultDao`, `ResultDatabase`, `ListConverter` |
| `data/remote/` | `ApiService` (Retrofit interface), `RemoteDataSource` |
| `data/model/` | `Result`, `Response`, `Dates` — TMDB DTOs |
| `feature/splash/` | Compose splash screen: icon, name and `BuildConfig.VERSION_NAME`, then hands off to `MainActivity` after 2 s |
| `feature/main/` | Home tabs: `movie/` and `tv/` fragments, vertical/horizontal adapters, `MainViewModel` |
| `feature/detail/` | Detail screens (`DetailActivity`, `DetailActivityV2`) and `DetailViewModel` |
| `feature/favourite/` | Favourite list, `movie/` and `tv/` fragments, `FavouriteViewModel` |
| `feature/search/` | Search screen, `movie/` and `tv/` fragments, `SearchViewModel` |
| `feature/notificationSetting/` | Reminder toggles and `NotifiationSettingViewModel` (spelling is in the source) |
| `feature/custom/` | Shared tab adapters and the image slider fragment |
| `notification/` | `AlarmReceiver`, `MessagingService`, `NotificationHelper` |
| `widget/` | `FavouriteWidget`, `StackRemoteViewsFactory`, `StackWidgetService` |
| `utils/` | `Const`, `Utils`, blur extensions/transformation, Coil setup, the `imageloading/` painters and widgets |

## 4. Storage

- **Room** — `ResultDatabase` (version 1, `exportSchema = false`) under the name in
  `Const.DATABASE_RESULT`; it holds the favourite rows only. `ListConverter` stores the genre ID list
  (`List<Int>`) as a JSON string through Gson.
- **SharedPreferences** — `SharedPreferenceHelper` stores the selected language, the two alarm
  states and the FCM token.
- Favourites are the only local write path; every other read is remote.

## 5. Configuration and build variants

`app/build.gradle` resolves `TMDB_API_KEY` from `-PTMDB_API_KEY`, then `local.properties`, then the
environment, and throws during configuration when it is absent — so every task, `tasks` included,
fails until the key is set. The key and the endpoint constants (`baseUrl`, the image hosts, the
`movie`/`tv`/`popular`/… path segments) become `BuildConfig` fields; nothing is hardcoded in source.

| Variant | Difference |
|---|---|
| `debug` | adds Chucker and the OkHttp body logger, so every TMDB request and response is inspectable |
| `release` | Chucker no-op artifact, `minifyEnabled false`, unsigned — the release build needs no keystore |

`app/google-services.json` is optional: without it the Google Services plugin is skipped, the build
still succeeds, and push notifications do nothing at runtime.

## 6. Background work

- **Reminders** — `NotificationSettingActivity` toggles both alarms and calls
  `AlarmReceiver.setupAlarm` / `cancelAlarm`, which register a daily `setInexactRepeating` alarm
  (07:00 daily, 08:00 new-release) through `AlarmManager` and show the notification on fire.
- **Push** — `MessagingService` receives FCM messages and shows them through `NotificationHelper`.
- **Widget** — `StackWidgetService` serves `RemoteViews` from `StackRemoteViewsFactory`, backed by the
  favourite rows.

## 7. Known deviations

- The `notificationSetting/` package keeps the misspelling `NotifiationSettingViewModel`; renames
  touch layouts and factories, so they are done deliberately rather than in passing.
- `feature/detail/` carries both `DetailActivity` and `DetailActivityV2`; every current entry point
  (search, favourites, a notification tap) launches `DetailActivity`.
- Room is at schema version 1 with no migrations, so a schema change needs an explicit migration or
  a destructive fallback decision.
