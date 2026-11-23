## What changed

<!-- One or two sentences. Link the issue: "Closes #123". -->

## Why

<!-- The problem this solves. -->

## How it was verified

<!-- Commands you ran and what they returned. Example:
./gradlew :app:testDebugUnitTest -> BUILD SUCCESSFUL, 9 tests
./gradlew lint                  -> 0 errors
./gradlew :app:assembleRelease  -> BUILD SUCCESSFUL
-->

## Checklist

- [ ] Scope is a single logical change; no unrelated edits.
- [ ] Layer boundaries respected (screen → `ViewModel` → `Repository` → data sources).
- [ ] `./gradlew :app:assembleDebug` and `./gradlew :app:testDebugUnitTest` pass.
- [ ] `./gradlew lint` reports no errors.
- [ ] No secrets, `google-services.json`, keystores or built artifacts staged.
- [ ] `README.md` updated if behaviour, setup or configuration changed.
- [ ] PR title follows Conventional Commits (`feat(scope): subject`).
