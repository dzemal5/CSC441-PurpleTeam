# Changelog

### Added

- Automatic song search on the Discover screen:
  - Floating Material 3 search bar anchored above the bottom tabs.
  - Instant filtering by song title and artist, case-insensitive and trimmed.
  - Placeholder text, clear button, and IME Search action.
  - "No songs match …" empty state.
  - Query survives switching between Discover and Detail.
  - Search bar moves above the on-screen keyboard and the song list gets extra
    bottom padding so the last row is not covered.
- Glass magnifier artwork (`search.webp`) as the search bar leading icon.
- Purple note artwork (`tab_discover.webp`) as the Discover tab icon.
- Blue info badge artwork (`tab_detail.webp`) as the Detail tab icon.
- `.gitattributes` to keep Gradle/shell scripts and source files on consistent
  line endings and to mark WebP/JAR files as binary.
- `material-icons-core` dependency for the search clear icon.- Supabase backend groundwork:
  - Database schema, read/RLS policy, and 10 sample song records.
  - JavaScript configuration for Supabase access (`config.js`, `web_config.js`).
  - Supabase setup notes and README backlog entries.
- Standard Android Gradle project under `android/`:
  - Gradle 9.6 wrapper with checksum, AGP 9.5.3, Kotlin 2.2.10, Compose BOM
    2026.02.01, Navigation Compose 2.8.8, and a version catalog.
  - `ui/data/domain` package structure.
  - Navigation Compose with Discover and Detail tabs.
  - Discover list backed by a Supabase GET request, with loading, error, and
    retry states.
  - Cache-based Detail screen so the selected song loads without a second
    request.
  - Material 3 theme, launcher icons, backup/data-extraction rules, and network
    configuration using `BuildConfig` Supabase values.
- Initial unit and instrumented test scaffolding.

### Changed

- Full app identity rename:
<!--- Hopefully should fix the cross-device issues -->
  - Package, namespace, and application ID:
    `edu.lemoyne.android` → `edu.lemoyne.orchestrate`.
  - Root Gradle project: `android` → `Orchestrate`.
  - Compose theme: `AndroidTheme` → `OrchestrateTheme`.
  - XML theme: `Theme.Android` → `Theme.Orchestrate`.
  - `versionCode` 1 → 2 and `versionName` 1.0 → 1.1.
  - Instrumented test package and package-name assertion updated.
- Discover header text: "Discover" → **"Music Discovery"**, keeping the note
  logo beside it.
- App entrypoint remains `MainActivity` via `AndroidManifest.xml`; no Kotlin
  `main()` or batch-file entrypoint was introduced.
- Supabase image and Spotify URLs are trimmed before use, so rows with leading
  spaces still load correctly.
- Replaced the flat `android/` source layout with the standard
  `android/app/src/...` project layout.
- Reworked the Android UI around the simpler Discover → Detail flow.

### Fixed

- Discover no longer stays on the loading spinner when the 15-second request
  timeout expires. `TimeoutCancellationException` now produces the normal error
  state with a retry action.
- Discover song rows and Detail screen display trimmed image URLs.
- `android/.gitignore` now ignores `/.idea/`, `/.kotlin/`, local properties,
  and build output.

### Removed

- Old role-specific drawables `discover.webp` and `details.webp`; they were
  replaced by the tab-specific artwork above.
- Tracked Android Studio `.idea/` files, so Android Studio regenerates
  machine-specific settings on import instead of inheriting a local `jbr-25`
  path and AVD configuration.
- Unused `foojay-resolver-convention` Gradle plugin, reducing sync downloads.
- Login and authentication flow.
- Filter screen and filter view model.
- Liked/favorites screen, repository, and DTO code.
- Supabase auth interceptor, session manager, and unused app container wiring.
- Unused song-filter domain model and related repository interfaces.
