# Modrinth Companion

An Android app (Kotlin + Jetpack Compose + Material 3 Expressive) for browsing
Modrinth — search mods, modpacks, resource packs, shaders, data packs and
plugins, view project details and versions, sign in, and manage your
collections (Modrinth's equivalent of modpack folders/playlists).

## Features

- **Discover tab** — search across all Modrinth project types with live,
  debounced search and type filter chips.
- **Project detail** — icon, description, download/follower counts,
  client/server-side support, and a scrollable version list with direct
  download links.
- **Sign in** — via a Modrinth Personal Access Token (see below).
- **Collections tab** — view, create, delete your collections, and remove
  projects from them; add projects to a collection from any project page.
- **Material 3 Expressive** throughout: `MaterialExpressiveTheme`, the
  expressive motion scheme, dynamic color on Android 12+, and a Modrinth-green
  fallback palette on older devices.

## Why a token instead of "Login with Modrinth"?

Modrinth's OAuth flow requires a registered OAuth application (client ID +
redirect URI) that only Modrinth can issue — there's no public, unauthenticated
OAuth client any third-party app can ship with. The officially supported
alternative for personal/unofficial apps is a **Personal Access Token (PAT)**:

1. Go to `modrinth.com/settings/pats` (the app has a shortcut button on the
   sign-in screen).
2. Create a token with the scopes you want (at minimum `USER_READ` and
   `COLLECTION_READ`/`COLLECTION_WRITE` for the collection features).
3. Paste it into the app's sign-in screen.

The token is stored locally in an app-private DataStore file and only ever
sent as an `Authorization: Bearer …` header to `api.modrinth.com`. If you'd
rather build out real OAuth later, register an app at
`modrinth.com/settings/applications` and swap `LoginScreen`/`AuthViewModel`
for an OAuth 2.0 authorization-code flow using the client ID you get back —
the rest of the app (repository, screens) doesn't need to change.

## Project structure

```
app/src/main/java/com/modrinth/companion/
  data/
    model/        Kotlinx-serialization DTOs matching the Modrinth API
    network/      Retrofit interface + OkHttp/Retrofit setup
    auth/         DataStore-backed token storage
    repository/   Single repository the UI talks to
  ui/
    theme/        Material 3 Expressive color scheme, type scale, theme
    navigation/   NavHost + bottom navigation
    search/       Discover tab (search + filters)
    detail/       Project detail + versions
    auth/         Sign-in screen
    profile/      Signed-in user profile
    collections/  Collections list + collection detail
    components/   Shared composables (ProjectCard, etc.)
```

No dependency-injection framework is used — a small hand-written
`ViewModelFactory` wires the single `ModrinthRepository` (created once in
`ModrinthApplication`) into each screen's ViewModel, which keeps the project
easy to read without pulling in Hilt/Koin.

## Building

1. Open the `ModrinthApp` folder in Android Studio (Ladybug/2024.2 or newer —
   it needs a recent enough AGP/Kotlin for Compose 1.4 Expressive).
2. Let Gradle sync — it will pull dependencies from Google's and Maven
   Central's repositories, so you need normal internet access (this sandbox
   couldn't reach `dl.google.com`, so the project hasn't been compiled here;
   double-check the sync succeeds on your machine).
3. Run on a device/emulator with **API 26+** (Android 8.0). Dynamic color
   kicks in automatically on Android 12+.

## Notes / things you may want to extend

- `material3:1.4.0-alpha14` is what currently ships Material 3 Expressive
  (`MaterialExpressiveTheme`, `MotionScheme.expressive()`). Bump this to
  whatever the latest stable/alpha release is when you sync — the Expressive
  APIs are still moving.
- Search only requests `project_type` + `categories` facets right now; the
  Modrinth API also supports facets for loader, game version, license, etc.
  — easy to add more `FilterChip` rows wired into
  `ModrinthRepository.search()`.
- Version downloads open the file's direct URL in the browser/download
  manager via `LocalUriHandler`; if you want in-app downloads you'd swap that
  for `DownloadManager` or OkHttp streaming to storage.
- No local caching/offline support yet — everything is a live network call.
