# zplex-android

ZPlex is the Android client for **ZPlex Labs**, a self-hosted, Emby-like personal media
platform. The app is a pure client of the `zplex-api` backend — it never talks to Google
Drive, TMDB, or OMDB directly. Library indexing (Drive scan + TMDB/OMDB enrichment) runs
server-side in `zplex-sync`; playback streams through `zplex-stream` via short-lived signed
grants. See the root `ARCHITECTURE.md` for the full system design.

---

## ✨ Key Features

* 🎬 **Streaming & Offline Support** – Watch instantly via a stream grant, or download the
  original file for offline playback.
* ⏯ **Smart Playback** – Server-side watch progress (multi-device), resumes where you left
  off, auto-advances to the next episode.
* 🔍 **Search** – Debounced search over the day's suggestion catalog.
* 👤 **Accounts** – Per-user capabilities, library/rating access, on-device profile
  switching, and a PIN-gated kids mode — all enforced server-side.
* 🛡️ **Admin** — user management, capabilities, per-user blacklist, for capability holders.

---

## 📸 App Screenshots
Home|Library|Details
:-----:|:-------------------------------:|:-----------:|
![Home](/images/home.jpg)|![Library](/images/library.jpg)|![Details](/images/details.jpg)

---

## 🧩 How It Works

* Sign in with an account provisioned by a server admin (self-signup is disabled; the
  first admin is seeded from the backend's `ADMIN_PASSWORD` env var).
* The app browses the catalog `zplex-sync` has already indexed and enriched — no Drive
  credentials or folder-naming conventions are needed on-device.
* **Stream** directly (a short-lived signed grant authorizes the Cloudflare Worker), or
  **download** the original file (never re-encoded) for offline playback.
* Watch progress, watchlist, and played state sync through `zplex-api` across devices.

---

## 🚀 Getting Started

### Prerequisites

* Android Studio
* JDK 17
* Android SDK 31+ (compileSdk 37.1)
* A running `zplex-api` + `zplex-stream` backend (see their READMEs) to log in against

### Local Development Setup

1. Clone the repository:

```bash
git clone https://github.com/ZPlexLabs/zplex-android.git
cd zplex-android
```

2. Open in Android Studio, let Gradle sync, then build & run. Log in with an account
   provisioned on your `zplex-api` instance.

### Environment variables

`zplex-android` does not require any app-specific environment variables for build or runtime.

The app receives server configuration (including `streamingHost`) from `zplex-api`
`GET /api/config` after login. Ensure your backend services are configured with their
required env vars (see the READMEs for `zplex-api`, `zplex-stream`, and `zplex-sync`).

### Build & Toolchain

Multi-module build (`app`, `core/*`, `player:mpv`, and `feature/*` API/implementation pairs).
Uses **AGP 9.3.1 with its built-in Kotlin**; the Compose and serialization plugins are
2.4.21, and KSP2 is enabled (`ksp.UseKSP2=true`).
Plugin and library versions are centralized in `gradle/libs.versions.toml`. The
`build-logic` included build provides `zplex.android.library`, `zplex.compose`, and
`zplex.hilt` convention plugins for shared module configuration.

Key pinned dependency versions (latest stable, audited):

| Component | Version | Component | Version |
|-----------|---------|-----------|---------|
| Gradle | 9.7.0 | AGP | 9.3.1 |
| Kotlin Compose/serialization plugins | 2.4.21 | KSP | 2.3.16 |
| Hilt (Dagger) | 2.61 | AndroidX Hilt Compose | 1.4.0 |
| Compose BOM | 2026.12.00 | Material 3 | 1.5.0 |
| compileSdk | 37.1 | targetSdk | 37 |
| minSdk | 31 | kotlinx.serialization | 1.13.0 |
| Coil | 3.7.0 | OkHttp | 5.5.1 |
| Retrofit | 3.0.0 | AndroidX Core | 1.20.0 |
| Room | 2.8.5 | DataStore | 1.3.0 |
| Lifecycle | 2.11.1 | WorkManager | 2.12.0 |

### Module boundaries

`core:model` owns shared contracts and serializable types; `core:common` owns connectivity
and general utilities; `core:network` owns Retrofit and HTTP configuration; `core:database`
owns Room; `core:datastore` owns persisted state; `core:data` owns repositories, paging, and
cache orchestration; `core:designsystem` and `core:ui` own shared visual and Compose primitives;
`core:image`, `core:player`, and `core:download` own image, player contracts/value types, and
download concerns. `player:mpv` implements the player engine with the pinned arm64 mpv AAR.

Each feature is split into `api` contracts and `impl` screens/ViewModels: `home`, `library`,
`detail`, `offline`, `player`, `search`, `account`, `settings`, and `admin`. The app wires the
implementations and supplies the detail-pane content to the library feature, avoiding an
implementation-to-implementation dependency.

`compileSdk` uses Android 17 QPR1 (API 37.1), required by the selected Compose
artifacts; the app targets API 37 and retains `minSdk` 31.

### Android 17 (API 37) behavior review

* **Local network access:** API 37 requires `ACCESS_LOCAL_NETWORK` for LAN
  connections. The permission is requested only when the configured server host
  resolves to a local address or uses `.local`; denial is shown as an error.
  Public server hosts do not trigger this prompt.
* **Other target changes:** the app has no SMS/OTP integration or `MessageQueue`
  private-field reflection, and no app-side reflection or JNI code that changes
  `static final` fields was found. PIN entry uses secure text fields for the physical-keyboard password
  privacy behavior. No app-specific ECH policy is configured.
* **Runtime validation:** this issue was build-verified only. The existing Stage
  device pass targets Android 13, so it cannot validate API 37-only behavior such
  as the local-network permission prompt or Android 17 memory limits.

Roboto Flex is bundled as the shared variable font (including its `slnt` axis).
Its SIL Open Font License is retained in `core/designsystem/src/main/assets/robotoflex/OFL.txt`.

Build timings on the WSL2 development machine (warm daemon and dependency cache):

| Build | T1.2 baseline | After catalog/conventions | Pre-split parallel | After module split parallel |
|-------|---------------|---------------------------|--------------------|----------------------------|
| Clean `:app:assembleDebug --no-build-cache` | 30 s | 32.1 s | 21.47 s | 22.56 s |
| No-op `:app:assembleDebug --no-build-cache` | 3.3 s | 3.0 s | 1.62 s | 2.21 s |

The issue #40 timings use Gradle `--parallel`; the clean run also used `--no-build-cache`.

---

### Continuous Integration

GitHub Actions runs on pushes and pull requests targeting `dev` or `main`, plus manual
dispatch. The workflow uses `actions/checkout@v7`, `actions/setup-java@v6` (Temurin 17),
`gradle/actions/setup-gradle@v6`, and `actions/upload-artifact@v7`. It runs
`./gradlew :app:assembleDebug` and retains the arm64 debug APK for three days.

---

## Compose Design System

The `:core:designsystem` module owns the shared theme, tokens, font, and Android resources:

* `ZplexTheme` — light and dark Material 3 color schemes, typography, and shapes.
* `ZplexTokens` and Roboto Flex — common typography and design tokens.

Shared MVI, adaptive layout, navigation, animation, snackbar, and state composables live in
`:core:ui`. Feature APIs own their contracts; feature implementations own their screens and
ViewModels. The app composes implementation modules, and feature implementations do not depend
on sibling implementations.

---

## Compose App Architecture

`:core:model` defines shared MVI markers, serializable models, `UiError`, and `Result`.
`:core:ui` supplies the Compose ViewModel base and shared UI helpers:

* `UiState`, `UiAction`, `UiEvent` — markers for immutable state, user intents, and one-off side effects.
* `MviViewModel<S, A, E>` — exposes `state` as a `StateFlow`, one-off `events` as a `Flow` (via a buffered `Channel`), plus `setState`/`sendEvent`/`onAction` helpers.
* `UiError` + `Result.fold` — map the shared `Result` type into UI-facing errors with a headline message and optional detail.
* `ConnectivityObserver` (`NetworkConnectivityObserver`) — a `callbackFlow`-based online/offline stream over `ConnectivityManager`, provided via Hilt (`ConnectivityModule`) in `:core:common`.

Navigation uses **Navigation-Compose**; feature ViewModels extend `MviViewModel` and render state with Compose, without Fragments or ViewBinding.

### Adaptive navigation shell

The `zechs.zplex.ui.shell` package hosts the Compose navigation shell for the rebuild:

* `ZplexAppShell` — wraps the app in `ZplexTheme` and a `NavigationSuiteScaffold` that renders a bottom bar on compact widths and a navigation rail on larger screens (via `currentWindowAdaptiveInfo()`), collapsing to `NavigationSuiteType.None` on full-screen detail/player destinations.
* `TopLevelDestination` — the Home/Movies/Shows/Downloads tabs; `ZplexRoutes` defines the shared `detail/{mediaType}/{tmdbId}` destination. Playback is a separate full-screen `PlayerActivity` (in `:feature:player:impl`) launched via `Intent` rather than a nav route.
* `ZplexNavHost` — the Navigation-Compose graph hosting the top-level and shared destinations.
* **Entry point** — `MainActivity` hosts a `ComposeView` (`composeShell`) that renders `ZplexAppShell` once `AuthState` is `LoggedIn`; while `LoggedOut` it shows the legacy `FragmentContainerView` running `:feature:account:impl`'s login/signup/server fragment graph. The old fragment-based main graph (`R.navigation.zplex_graph`) is no longer used as the logged-in destination.

### Polish

* **Snackbars** — `LocalSnackbarHostState` (`:core:ui`) is a `CompositionLocal<SnackbarHostState>` provided once by `ZplexAppShell`, which hosts a single `SnackbarHost` over the nav shell. Every screen's one-shot `ShowMessage` event calls `LocalSnackbarHostState.current` + `scope.launch { it.showSnackbar(...) }` instead of ad-hoc `Toast`s, so messages look and behave consistently app-wide.
* **Navigation transitions** — `ZplexNavHost` sets a consistent slide+fade `enterTransition`/`popExitTransition` (push) and fade `exitTransition`/`popEnterTransition` (reveal) across all destinations.
* **Haptics** — `LocalHapticFeedback` ticks on the Continue Watching long-press-to-remove gesture and on destructive confirm actions (logout, delete user, remove profile).
* **List animations** — list rows with a stable `key` (Admin users, Downloads, History, Profiles, Search results, Home rails) apply `Modifier.animateItem()` for smooth insert/remove/reorder.
* **Image placeholders** — every meaningful `AsyncImage` (poster/backdrop/still) paints `MaterialTheme.colorScheme.surfaceVariant` behind the image so loading/error states show a themed block instead of blank space; decorative overlays (e.g. title logos) are left transparent intentionally.
* **Accessibility** — the Admin capability rows use `Modifier.toggleable` on the row with `Checkbox(onCheckedChange = null)` so TalkBack exposes one merged toggle target instead of two overlapping ones.

### Home

The `:feature:home:impl` `home` package renders the Emby-style home screen in Compose:

* `HomeViewModel` (MVI) — loads Continue Watching (`MeRepository`, enriched with movie/show details for titles and backdrops) in parallel with the latest movies/shows rails (offline-first via `CatalogCacheRepository`), combining them into sealed `HomeRow`s. Pull-to-refresh re-subscribes the catalog flows and reloads Continue Watching; dismissing a resumed title is optimistic with rollback on failure.
* `HomeScreen` — a `PullToRefreshBox` over a `LazyColumn` with a hero carousel (`HorizontalPager`), a Continue Watching rail (per-item progress bar, long-press to remove), and poster rails. Card widths adapt to the window width; images load with Coil. Loading/empty/error use the shared `:core:ui` state composables.

---

### Browse (Movies & Shows)

The `:feature:library:impl` `browse` package hosts one generic, `MediaType`-parameterised browse feature reused by both the Movies and Shows destinations:

* **Paging3 data layer (`:core:data`)** — `MediaListPagingSource` wraps the page-numbered `movies`/`tvShows` endpoints (`PaginatedResponse` → `PagingSource`, stopping when `pageNumber >= pageCount`). `FilterQuery` holds the selected genre/rating/studio/year selections and renders them to the backend `filterBy` grammar. `BrowsePrefsStore` (`:core:datastore`) persists the sort, order, and filter selection per `MediaType`.
* **`BrowseViewModel` (MVI)** — an abstract base driving a `cachedIn` `Pager` flow off a sort/order/filter query `StateFlow`; changing the sort or filter re-issues the pager. Filter chip sections are derived from the cached server `ConfigResponse`. `MoviesBrowseViewModel`/`ShowsBrowseViewModel` supply the matching repository. Selections are restored from `BrowsePrefsStore` on start and saved on every change.
* **`BrowseScreen`** — a `LazyVerticalGrid` of poster cards (rating badge, Coil images) whose column count adapts to the window width (3–6 columns). A toolbar exposes a sort menu (field + asc/desc toggle) and a filter button (with active-count badge) opening a `ModalBottomSheet` of `FilterChip` sections. A draggable fast-scroll thumb rides the grid. On tablet-width windows (`≥ 840dp`) it becomes a list-detail two-pane, with a poster grid beside a live detail preview pane supplied by the app; narrower windows navigate to the detail route on tap. Paging load/empty/error states use the shared `:core:ui` composables. Both the Movies and Shows destinations reuse this generic implementation via `MoviesBrowseRoute`/`ShowsBrowseRoute`.

### Detail

The `:feature:detail:impl` `detail` package hosts a single `MediaType`-parameterised detail screen (`DetailRoute`/`DetailScreen`) reused for both movies and shows, standalone (full-screen from the browse/home tap) or embedded in the browse two-pane:

* **`MediaDetailViewModel` (MVI)** — parallel-loads watchlist, played, continue-watching, and playlist state alongside the `MovieDetails`/`TvShowDetails` fetch. It derives the header (logo/backdrop/poster + meta line), resume progress (from the matching continue-watching entry), the playable file, and watchlist/played toggles. Actions (`Play`, `ToggleWatchlist`, `TogglePlayed`, `OpenTrailer`, `Download`, playlist add/create) drive optimistic state with rollback; one-shot events navigate to the player, open trailers, or toast messages. For shows it additionally loads seasons (`GET /api/tvshows/{tmdbId}/seasons`), the latest season's episodes, and computes the resume/next-up episode; `SelectSeason` lazily fetches a season's episodes, and `ToggleEpisodePlayed` marks per-episode played state (`seasonNumber`/`episodeNumber`) optimistically.
* **`DetailScreen`** — a scrolling backdrop-led layout with a title logo, a Palette-derived accent colour (`rememberAccentColor`), meta chips, a resume progress bar, a prominent Play/Resume button plus watchlist/played/playlist/trailer/download action icons, tagline, overview, director, and accent-tinted genre/studio/collection chips, followed by cast and crew rails. For shows, an episodes section adds a season dropdown, a Play/Resume next-up button, and per-episode rows (still image with play overlay, title, overview, resume progress bar, and a watched toggle). A `ModalBottomSheet` playlist picker adds the title to an existing or newly created playlist. Loading/error states use the shared `:core:ui` composables.

---

### Player (libmpv)

The `:feature:player:impl` module hosts a full-screen libmpv `PlayerActivity` through the `PlayerEngine` contract in `:core:player`. The `:player:mpv` implementation wraps the vendored `zechs.mpv` `MPVView`. The activity is launched by an `Intent` carrying a `PlayerArgs` payload — an ordered playlist of `PlayerItem`s (fileId, tmdbId, show/movie, title, S/E), a start index, and a resume position. The detail screen builds the playlist (the whole season from the chosen episode, for auto-advance) and hands it to the shell, which starts the activity.

* **`PlayerViewModel`** — resolves the playable URL through the stream-grant flow: it reads the cached `streamingHost` (`ConfigStorage`) and calls `StreamRepository.getStreamUrl(fileId, host)`, returning the worker URL plus the short-lived JWT grant.
* **`PlayerActivity`** — hosts the engine's view under a Compose overlay (`AndroidView`). The engine applies and checks the authorization-header and resume options, then uses a single `play()` path. It drives typed `PlayerEngine` events and surfaces state to Compose via a `PlayerHudState`. Controls include play/pause, ±10s skip, a scrubber, playback speed, audio/subtitle track pickers, aspect-ratio cycle, and Picture-in-Picture (button + `onUserLeaveHint`). Gestures: single-tap toggles controls, double-tap left/right seeks ∓10s, and vertical drags adjust brightness (left) / volume (right). Per-show audio/subtitle language choices persist via `PlayerPrefsStore` (Preferences DataStore) and re-apply on load. Direct-play only: if mpv reaches end-of-file without ever starting playback (no `PLAYBACK_RESTART`), the player shows a clear "format isn't supported on this device" message instead of transcoding.
* **Pinned engine artifact** — `player/mpv/libs/` contains the arm64 AAR for `zechs.mpv` build-15.1, its SHA-256 entry, and the matching `native-versions.txt`. To update, obtain the exact stable `build-*` release, verify it with `sha256sum -c SHA256SUMS`, replace the arm64 AAR and manifest, and update the artifact filename and checksum. The app builds arm64 only; the bundled native library has no other ABIs.
* **Watch state** — a 10-second heartbeat (and pause/stop/finish) reports progress via `MeRepository.updateProgress` (`PUT /api/me/progress`); playback resumes from the `PlayerArgs` position (seeded from continue-watching on the detail screen) using mpv's `start` option; the episode/movie is marked played once playback passes 90 %. When an item finishes and the playlist has more, an Up-Next card counts down 10 s (Cancel / Play now) before auto-advancing to the next episode.

---

### Search

The `:feature:search:impl` module adds a **Search** top-level tab. `SearchViewModel` (MVI) loads the day's searchable catalog once from `GET /api/suggestion/search` (`SuggestionsRepository.searchSuggestions()` → `SearchSuggestion(tmdbId, title, type)`), then filters it locally against a **300 ms-debounced** query flow. `SearchScreen` shows a search field with a clear button; an empty query lists the catalog under a "Suggested" header, a matching query renders the result rows, and a non-matching query shows an empty state. Tapping a row navigates to the shared detail destination (`mediaType`/`tmdbId`). The backend exposes no title query, so search operates over the returned suggestion set rather than the full library.

## Core Data and API Wiring

`:core:network` owns Retrofit interfaces and HTTP/JSON configuration; `:core:data` owns
repositories, paging, and cache orchestration:

* **Movies** — `MovieApi`/`MoviesRepository`: browse, latest, and `GET /api/movie/{tmdbId}` details (`MovieDetails`).
* **TV Shows** — `TvShowApi`/`TvShowsRepository`: browse, latest, `GET /api/tvshows/{tmdbId}` details (`TvShowDetails`), `GET /api/tvshows/{tmdbId}/seasons` (`Season`), and `GET /api/tvshows/{tmdbId}/seasons/{seasonId}` episodes (`Episode`).
* **Suggestions** — `SuggestionsRepository`: search suggestions (`GET /api/suggestion/search`) powering the Search tab.
* **Stream grants** — `StreamRepository` (see below).
* **Watch state** — `MeApi`/`MeRepository`: progress (`PUT /api/me/progress`), continue-watching, history, watchlist, and played state under `/api/me/*`. Uses the shared `MediaType` enum (`SHOW`/`MOVIE`) and `SafeApiCaller.callUnit` for `204 No Content` responses.
* **Playlists** — `PlaylistApi`/`PlaylistRepository`: list/create/rename/delete playlists and add/remove/reorder items under `/api/me/playlists/*`.
* **Admin** — `AdminApi`/`AdminRepository`: list users, update capabilities/access, delete users, and manage per-user blacklists under `/api/auth/admin/*` (requires the `UPDATE_USERS_CAPABILITIES` capability).

Shared credit models (`IdNamePair`, `Cast`, `Crew`, `Studio`) live under
`data.remote.api.media`. Snake_case JSON fields use kotlinx.serialization
`@SerialName` names. Retrofit responses use the network `Json` configuration;
DataStore serializers use a storage configuration that preserves explicit nulls
to retain the previous local-storage behavior.

### Offline cache

Catalog rails and server config are cached for offline use with a stale-while-revalidate strategy:

* **Room `catalog-cache`** — `CatalogCacheDatabase`/`CatalogCacheDao` store `CatalogItemEntity` rows keyed by a `cacheKey`. `CatalogCacheRepository` exposes SWR `Flow`s for latest movies/shows: cached rows emit first, then the network revalidates when online and the cache is stale (`> 15 min`).
* **Config DataStore** — `ConfigStore` persists the `ConfigResponse` (filters + streaming host) via Preferences DataStore; `ConfigRepository` saves on each successful fetch and exposes `cachedConfig` for offline reads.
* **SWR helper** — `networkBoundResource` (in `:core:data`) emits `CacheResource.Loading/Success/Error`, driven by `ConnectivityObserver` (`:core:common`) for the online check.

### Offline downloads

The `:core:download` module hosts the download engine that fetches the **original file** (never re-encoded) to internal app storage; Room schemas and DAOs live in `:core:database`:

* **Room `downloads`** — `DownloadsDatabase`/`DownloadDao` persist a `DownloadEntity` per item (stable `id` = `movie_<tmdbId>` or `show_<tmdbId>_s<season>_e<episode>`) tracking `status` (`QUEUED/RUNNING/PAUSED/COMPLETED/FAILED`), `downloadedBytes`/`totalBytes`, `filePath`, and media metadata. `DownloadRepository` exposes `observeDownloads()`, `enqueue()`, `pause()`, `resume()`, `cancel()`, and `delete()`.
* **`MediaDownloadWorker`** — a WorkManager `CoroutineWorker` (unique work keyed by download `id`) that requests a fresh stream grant, streams `{streamingHost}/api/stream/{fileId}` with a `Bearer` token to `filesDir/zplex-downloads/<id>.part`, then renames to `<id>` on completion. It runs as a foreground service (`dataSync`) with a progress notification carrying **Pause**/**Cancel** actions handled by `DownloadControlReceiver`.
* **Byte-resume** — pausing cancels the worker but keeps the `.part` file; resuming re-requests a grant and continues with an HTTP `Range` request from the last saved offset. If the server ignores the range and returns `200`, the partial file is discarded and the download restarts.
* **Integration** — the worker is registered through the app's existing `DelegatingWorkerFactory`; the `download_client` OkHttp client uses no read/write timeout for long transfers.

### Downloads UI & offline playback

The `:feature:offline:impl` Compose module renders the **Downloads** top-level tab. `DownloadsViewModel` (MVI) observes `DownloadRepository.observeDownloads()` and maps database entities into the API module's `DownloadItem` model; `DownloadsScreen` lists each item with title/subtitle, a progress bar for active/paused transfers, a status line (queued, bytes, paused, size, or error), and total storage used in the app bar. Row actions map to the engine: **Pause/Cancel** while running, **Resume/Cancel** when paused or queued, **Retry/Delete** on failure, and **Play/Delete** once completed.

* **Download trigger** — the detail screen's *Download* action enqueues a `DownloadRequest` (the movie's playable file, or a show's next-up/first-available episode) via `DownloadRepository`.
* **Offline playback** — `PlayerViewModel.resolveStream()` first checks `DownloadRepository.completedFile(fileId)`; if a finished local file exists it plays that path directly (no grant, no network), otherwise it falls back to a stream grant. This makes downloaded titles play automatically whether or not the device is online.

### Account / Settings

The `:feature:settings:impl` module renders the **Account** top-level tab (`AccountViewModel`/`AccountScreen`, MVI):

* **Profile** — name, `@username`, and an "Adult content enabled" flag read from `UserStorage.userFlow()`.
* **Capabilities** — the user's own `capabilities: List<Int>` resolved to labels via `ConfigStorage.getCapabilities()` (the server-driven `Capability{id,label,description}` catalog), rendered as chips. There's no self-service endpoint for a user's own library/rating access (`allowedLibraries`/`maxRatingRank`/`allowUnrated` are only returned by the admin-only user list), so non-admins see capabilities only — full access details are visible to admins via the Admin screen.
* **Theme** — a `SingleChoiceSegmentedButtonRow` (System/Light/Dark) backed by `ThemePrefsStore` (`:core:datastore`, Preferences DataStore). `ZplexAppShell` collects the same store via a small `ThemeViewModel` and passes `darkTheme` to `ZplexTheme`, so the toggle applies instantly app-wide.
* **Server info** — the configured `streamingHost` and the app's `versionName` (read from `PackageManager` at runtime, avoiding a cross-module `BuildConfig` dependency).
* **Logout** — confirm dialog clears `SessionStorage`/`UserStorage`; `MainActivity`'s reactive `AuthState` collector then flips back to the legacy login flow automatically.
* **Hub rows** — Watch history, Admin (only shown when the user holds the `UPDATE_USERS_CAPABILITIES` capability), Switch profile, and Kids mode navigate to shared routes.

### Profile switch

`SavedAccountsStore` (`:core:datastore`, DataStore + kotlinx.serialization) keeps every
account that has ever logged in on the device (`SavedAccount{username, firstName,
lastName, accessToken, refreshToken, capabilities, isAdult, tokenType}`);
`LoginViewModel` upserts into it on every successful login. `AccountSwitchRepository` exposes:

* `switchTo(account)` — writes the saved tokens/profile straight into `SessionStorage`/`UserStorage`, flipping `MainActivity`'s reactive `AuthState` to that account instantly, with no network round-trip.
* `addAccount()` — clears the *active* session only (kept in the saved list) so a different account can log in without losing the others.
* `removeAccount(username)` — drops a saved account, also clearing the active session if it was the one removed.

The `:feature:account:impl` `profiles` package (`ProfilesScreen`, reached from the Account hub's *Switch profile* row) lists saved accounts with the active one checked, tap-to-switch, per-account remove (confirm dialog), and an *Add account* action (confirm dialog, since it signs the current profile out).

### Kids mode

`KidsModeStore` (`:core:datastore`) holds an `isEnabled` flag and a **hashed** (SHA-256, never plaintext) 4-digit exit PIN. The Account hub's *Kids mode* row opens `:feature:account:impl`'s `kids` package (`KidsModeSetupScreen`): the first time it's enabled it prompts to set the PIN (enter + confirm); afterwards enabling reuses the stored PIN. `ZplexAppShell` collects `KidsModeViewModel.isEnabled` and, while true, narrows the navigation suite to **Home/Movies/Shows only** and overlays a lock icon that prompts for the PIN to disable kids mode again. Content itself is already scoped to the profile's rating ceiling server-side (see Admin's access section above) — kids mode only simplifies the client navigation and adds the exit PIN.

### Watch history

The `:feature:settings:impl` `history` package (`HistoryViewModel`/`HistoryScreen`, reached from the Account hub's *Watch history* row) loads `GET /api/me/history` — the same `ContinueWatchingItem` rows as Continue Watching, but the *full* history rather than only in-progress titles — and enriches each with a title/poster via `MoviesRepository`/`TvShowsRepository` (mirroring `HomeViewModel`'s Continue Watching enrichment). Each row shows a poster, title, episode subtitle for shows, and a progress bar; the trailing close icon clears the item optimistically via `MeRepository.dismissContinueWatching(id)` (the same endpoint that dismisses a Continue Watching card, since history and continue-watching share the underlying `watch_progress` row).

### Admin

The `:feature:admin:impl` Compose module implements the Account hub's **Admin** entry (`GET /api/auth/admin/users` and friends):

* **User list** (`AdminUsersScreen`) — every account with an "Admin" badge for `UPDATE_USERS_CAPABILITIES` holders, a delete action (confirm dialog), and tap-through to the edit screen.
* **Edit screen** (`AdminEditScreen`, route `admin/{username}`) — capability checkboxes (labels from `ConfigStorage.getCapabilities()`), library access chips (`Movies`/`Shows`, ids 1/2 mirroring the backend's `Library` enum) and a rating-ceiling chip row (mirroring `RatingRank` 1-5, plus a "No ceiling" value), an "allow unrated" switch, and a blacklist manager. Saving calls `updateCapabilities` + `updateAccess` together.
* **Blacklist** — existing entries (shown as `MEDIATYPE #tmdbId`, since blacklist responses don't include titles) can be removed; new entries are added by searching the same 25-item suggestion catalog used by the Search tab (client-side filtering — see the Search section's note on the backend's lack of full-text search) and calling `addBlacklist`.

---

## 🎥 Streaming Architecture

### Stream Grants

The app uses **short-lived stream grants** (valid ~2 minutes) to access media files through a Cloudflare Worker:

1. **Request Grant**: Call `StreamRepository.getStreamUrl(fileId, streamingHost)` to obtain a signed JWT grant from the backend (`GET /api/stream/grant/{fileId}`).
2. **Build URL**: The repository constructs the worker URL: `{streamingHost}/api/stream/{fileId}`.
3. **Stream Content**: Use the grant as a Bearer token in the Authorization header when requesting the stream.

The backend verifies that:
- User has `STREAM` capability
- File belongs to an allowed library
- Content rating is permitted
- File is not blacklisted

The worker verifies:
- JWT signature is valid
- `fileId` in token matches the requested path
- Grant has not expired

**Usage example:**

```kotlin
// In a ViewModel or use case
val streamingHost = configRepository.config().data.streamingHost
val result = streamRepository.getStreamUrl(fileId, streamingHost)

when (result) {
    is Result.Success -> {
        val (url, token) = result.data
        // Pass url + token to player
        // Player must set Authorization: Bearer {token}
    }
    is Result.Error -> {
        // Handle 403 (access denied) or other errors
    }
}
```

> Grants expire after ~2 minutes. The player should re-request a grant on 401 responses to handle expiration.

---

## 🔗 Related Projects

* **[DriveStream](https://github.com/itszechs/DriveStream)** – A Google Drive client app with **MPV integration** for streaming video files.
  ZPlex builds on similar ideas, providing a richer media library experience with indexing, offline playback, and TMDB metadata.

---

## 🙏 Credits

* [TheMovieDB](https://www.themoviedb.org/) – for metadata & search API
* [FileBot](https://www.filebot.net/) – for file naming conventions
* [Plex](https://www.plex.tv/) – inspiration for idea
* [mpv-android](https://github.com/mpv-android/mpv-android) – for MPV build scripts used in the project

---

## 📜 License

This project is licensed under the [MIT License](LICENSE).
