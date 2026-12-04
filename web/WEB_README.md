# Music Discovery Website

## Pages

- index.html (Discover)
- details.html (Song Details)

## Future Pages

- filter.html
- liked.html

## Technology

- HTML5
- CSS3
- JavaScript
- Supabase REST API

## Database Table

songs

## Fields

- id
- title
- artist
- album
- category
- description
- image_url
- release_year
- spotify_url

## Features Implemented

### Discover Page

Displays songs dynamically from the Supabase database.

Each song card includes:

- Album art
- Song title
- Artist
- Category

Additional functionality:

- Search songs by title
- Search songs by artist
- Search songs by category
- Refresh songs button
- Responsive layout for desktop and mobile devices

### Song Details Page

Displays detailed information for a selected song.

Information shown:

- Album art
- Title
- Artist
- Album
- Category
- Release year
- Description
- Spotify link

Additional functionality:

- Back to Discover button
- Dynamic loading based on selected song ID
- Responsive layout for desktop and mobile devices

## Data Source

Supabase REST API

Table:

- songs

Project URL:

- https://hvdfsykilbgpyvfacgpe.supabase.co

## File Structure

```text
web
│
├── assets
│   └── icons
│       ├── discover.webp
│       ├── details.webp
│       └── icon.webp
│
├── css
│   └── styles.css
│
├── js
│   ├── config.js
│   ├── discover.js
│   └── details.js
│
├── index.html
├── details.html
├── WEB_README.md
└── SUPABASE.md
```

## Completed Functionality

- Supabase database integration
- Dynamic song retrieval
- Song search functionality
- Song details page
- Spotify integration through song links
- Responsive design
- Custom styling and branding
- Icon-based navigation elements

## Future Improvements

- Filter page
- Liked songs page
- User accounts
- Favorites storage
- Song ratings
- Advanced category filtering
- Enhanced music recommendations