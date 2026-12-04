# Orchestrate — Music Discovery for Android

## Overview

Users can browse songs, search for songs, and view detailed
information about each one. Clients can retrieve song records from the same
Supabase REST API, so the two platforms present the same catalog.

The Android app focuses on two functional views:

- **Discover View** — the full song list with instant search by title or artist.
- **Song Details View** — artwork and metadata for the selected song, including
  a link to open the track in Spotify.

## Features

- **Song catalog** loaded from Supabase with `GET /rest/v1/songs`.
- **Instant search** that filters the loaded list by title or artist,
  case-insensitively, with a clear button and keyboard search action.
- **Song details** including cover art, title, artist, category, description,
  album, release year, and a Spotify button.
- **Selection caching** in `SharedPreferences`, so the Details tab can show the
  chosen song without making a second network request.
- **Loading, error, and retry states** for network requests, including a
  15-second timeout so the UI never stays on the spinner indefinitely.
- **Responsive detail layout** that switches to a two-column arrangement in
  landscape and scrolls in portrait.
- **Material 3 theming** with light/dark support and dynamic color on
  Android 12+.
- **Bottom navigation** between the Discover and Detail tabs; the Discover list
  and search query survive tab switches.

## Architecture

The app follows a small layered structure: Compose screens observe view models,
view models call a repository, and the repository talks to the Supabase REST API
through Retrofit.

```text
MainActivity
|_ AppNavigation (bottom tabs)
    |_ DiscoverScreen -> DiscoverViewModel -|
    |_ SongDetailScreen -> SongDetailViewModel -|
                                               v
                                        SongRepository
                                        |_ SharedPreferences (cached song)
                                        |_ SupabaseApi (Retrofit)
                                                  |
                                                  v
                                         Supabase REST API
```

**Data flow**

1. `DiscoverViewModel` requests the song list when it is created.
2. `SongRepository` calls `SupabaseApi.getSongs()`; the shared OkHttp client
   adds the Supabase `apikey` header through an interceptor.
3. The view model exposes the result as `UiState.Loading`, `UiState.Success`, or
   `UiState.Error`.
4. Tapping a song caches it locally and switches to the Detail tab.
5. `SongDetailViewModel` observes the cached song and renders the Details view
   without another network call.

## Project Structure

```text
android/
|- app/
|   |- build.gradle.kts              
|   └- src/main/
|       |- AndroidManifest.xml
|       |- java/edu/lemoyne/orchestrate/
|       |   |_ MainActivity.kt
|       |   |_ data/
|       |   |   |_ remote/           
|       |   |       |_     SupabaseApi.kt
|       |   |       |_     NetworkModule.kt
|       |   |    repository/       
|       |   |       |_     SongRepository.kt
|       |   |_ domain/model/   
|       |   |       |_     Song.kt
|       |       |_ ui/          
|       |       |   |_ common/   
|       |       |   |   |_ Components.kt
|       |       |   |   |_ UiState.kt    
|       |       |   |_ detail/         
|       |       |   |   |_ SongDetailScreen.kt
|       |       |   |   |_ SongDetailViewModel.kt
|       |       |   |_ discover/         
|       |       |   |   |_ DiscoverScreen.kt
|       |       |   |   |_ DiscoverViewModel.kt
|       |       |   |   |_ SongSearchBar.kt
|       |       |   |_ navigation/       
|       |       |   |   |_ AppNavigation.kt
|       |       |   |   |_ Screen.kt
|       |       |   |_ theme/         
|       |       |   |   |_ Color.kt
|       |       |   |   |_ Theme.kt
|       |       |   |   |_ Type.kt
|       |_ res/      
|       |   |_ drawable/
|       |   |       |_ icon.webp 
|       |   |       |_ search.webp
|       |   |       |_ tab_detail.webp
|       |   |       |_ tab_discover.webp 
|_ build.gradle.kts                  
|_ settings.gradle.kts               
|_ gradle.properties                
```

## Installation

- Android Studio with an Android SDK that includes API 37.
- A device or emulator running Android 11 (API 30) or newer.
- A Supabase project with the `songs` table. The project URL and publishable
  anon key are configured in `gradle.properties`.

### Build and run

Open the `android/` directory as the project root in Android Studio, let Gradle
sync, and run the `app` configuration on a device or emulator.

## REST API and Song Model

The app uses a single read-only endpoint:

```http
GET {SUPABASE_URL}/rest/v1/songs
  ?select=id,title,artist,album,category,description,image_url,release_year,spotify_url
  &order=id.asc
apikey: {SUPABASE_ANON_KEY}
```

The response is parsed into the `Song` data class:

| Field | Type | Notes |
| -- | -- | -- |
| `id` | `Long` | Primary key |
| `title` | `String?` | Song title |
| `artist` | `String?` | Artist name |
| `album` | `String?` | Album name |
| `category` | `String?` | Genre / category label |
| `description` | `String?` | Short description |
| `image_url` | `String?` | Cover art URL (`imageUrl` in Kotlin) |
| `release_year` | `Int?` | Release year (`releaseYear` in Kotlin) |
| `spotify_url` | `String?` | Spotify track link (`spotifyUrl` in Kotlin) |

The columns are selected explicitly so the app does not depend on the database's
`create_at` column. Image and Spotify URLs are trimmed before use so values with
stray whitespace still work.

## AI Usage

I used local AI to:
  1. recreate the images into an actual professional looking design from the original.
  2. audit my codebase multiple times to ensure higher standards and good practice in coding.
  3. automate busywork tasks, such as running ffmpeg scripts to downscale images from 1024->512
I used cloud AI to:
  1. audit my codebase further
  2. help with naming conventions 
  3. assist in locating methods to implement in the codebase
  4. pointing out small issues that I might otherwise overlook
