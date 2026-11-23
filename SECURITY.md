# Security Policy

## Supported versions

This is a side-project Android app distributed as source. Only the latest commit on `master` is
supported; there are no maintained release branches.

## Reporting a vulnerability

**Do not open a public issue for a security problem.**

Use GitHub's private vulnerability reporting on this repository:

1. Go to <https://github.com/anangkur/movie-ku/security/advisories/new>.
2. Describe the issue, the affected commit, and the steps to reproduce.

You can expect an acknowledgement within a week and a decision on a fix timeline after that. Please
give us a reasonable window to ship a fix before publishing details.

## Threat model — what this app can and cannot protect

Movie Ku is a **client-side Android app**. It has no server of its own: it reads public catalogue data
from the TMDB API, caches favourites in a local Room database, and — if the developer supplies a
Firebase project — receives push messages. There is nothing on a server to break into.

In scope — please report:

- **Credential leakage in the source tree.** A committed API key, signing key or service account
  file is treated as compromised and must be rotated by the maintainer.
- **Data exposure between apps.** The app exposes two permissions and a `ContentProvider`
  (`com.anangkur.movieku.READ_DATABASE` / `WRITE_DATABASE`, authority
  `com.anangkur.movieku.provider`) so the companion app can read favourites. A path that lets an
  unrelated app read or write beyond that documented surface, or an exported component that should
  not be exported, is a bug.
- **Cleartext or downgraded traffic.** The app talks to TMDB and Firebase over HTTPS only; a code
  path that sends requests in the clear is a bug.
- **Injection or unsafe deserialisation** with a realistic path from untrusted input (network
  payloads, intents, widget data) into the app process.
- **Dependency vulnerabilities** with a realistic exploit path in this app.

Out of scope — not vulnerabilities of this project:

- **The Firebase client key inside `google-services.json`.** Google's Android API keys are
  identifiers, not secrets; every install of every Firebase Android app ships one. Protection comes
  from the API restrictions configured in the owner's Google Cloud project. Missing or wrong
  restrictions are a configuration issue, not a leaked secret.
- **The TMDB API key compiled into an APK.** It is read from `local.properties` at build time and
  placed in `BuildConfig`; a released APK therefore contains it. The TMDB key of a public build is
  the maintainer's key with whatever restrictions TMDB applies — it is not a server-side secret.
  Never reuse a key found in a build; get your own at <https://www.themoviedb.org/settings/api>.
- **Attacks that need a rooted device or physical access with an unlocked bootloader.** The app does
  not claim to defend against a compromised OS.
- **The accuracy or availability of TMDB data**, and the content of posters, synopses or titles it
  returns.
- **The companion app** ([Movie Ku Consumer](https://github.com/anangkur/Movie-Ku-Consumer)) — it has
  its own repository.

## What the project does to keep secrets out of the repository

- `local.properties`, `google-services.json`, keystores (`*.jks`, `*.keystore`), Play signing
  exports, built bundles (`*.aab`, `*.apk`) and IDE folders are gitignored.
- The TMDB key is read at build time from `local.properties`, `-P` or the environment and exposed
  through `BuildConfig`; no key is hardcoded in source. The build stops when it is missing.
- The Firebase plugin is applied only when a developer supplies their own `google-services.json`.

## If you are forking

Supply your own TMDB key and, if you want push, your own Firebase project. Do not reuse credentials
that appear anywhere in this repository's history — anything that ever reached a public commit must
be assumed public and rotated.
