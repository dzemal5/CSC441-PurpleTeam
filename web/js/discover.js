const songsGrid = document.querySelector("#songs-grid");
const songsStatus = document.querySelector("#songs-status");
const songsCount = document.querySelector("#songs-count");
const refreshButton = document.querySelector("#songs-refresh");
const searchBox = document.querySelector("#song-search");

let allSongs = [];

function renderSongs(songs) {

    songsGrid.replaceChildren();

    for (const song of songs) {

        const card = document.createElement("button");

        card.type = "button";
        card.className = "song-card";

        card.addEventListener("click", () => {
            window.location.href =
                `details.html?id=${song.id}`;
        });

        if (song.image_url) {

            const cover = document.createElement("img");

            cover.className = "song-cover";
            cover.src = song.image_url;
            cover.alt = song.title;

            card.appendChild(cover);
        }

        const body = document.createElement("div");
        body.className = "song-body";

        const title = document.createElement("h2");
        title.textContent = song.title;

        const meta = document.createElement("small");
        meta.textContent =
            `${song.artist} • ${song.category}`;

        body.append(title, meta);

        card.appendChild(body);

        songsGrid.appendChild(card);
    }

    if (songsCount) {
        songsCount.textContent =
            `${songs.length} songs`;
    }
}

async function loadSongs() {

    songsStatus.textContent =
        "Loading songs from Supabase...";

    try {

        const url =
`${SUPABASE_CONFIG.url}/rest/v1/songs?select=id,title,artist,category,image_url&order=id.asc`;

        const response = await fetch(url, {
            headers: {
                apikey: SUPABASE_CONFIG.key,
                Authorization: `Bearer ${SUPABASE_CONFIG.key}`
            }
        });

        if (!response.ok) {
            throw new Error(`HTTP ${response.status}`);
        }

        allSongs = await response.json();

        renderSongs(allSongs);

        songsStatus.textContent =
            "Songs loaded successfully.";

    }
    catch (error) {

        console.error(error);

        songsStatus.textContent =
            `Could not load songs: ${error.message}`;
    }
}

if (searchBox) {

    searchBox.addEventListener("input", () => {

        const searchTerm =
            searchBox.value.toLowerCase().trim();

        const filteredSongs =
            allSongs.filter(song =>
                song.title.toLowerCase().includes(searchTerm) ||
                song.artist.toLowerCase().includes(searchTerm) ||
                song.category.toLowerCase().includes(searchTerm)
            );

        renderSongs(filteredSongs);
    });
}

if (refreshButton) {
    refreshButton.addEventListener("click", loadSongs);
}

loadSongs();