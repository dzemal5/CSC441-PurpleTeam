const detailsStatus =
    document.querySelector("#details-status");

const songDetails =
    document.querySelector("#song-details");

async function loadSong() {

    const params =
        new URLSearchParams(window.location.search);

    const songId =
        params.get("id");

    if (!songId) {

        detailsStatus.textContent =
            "No song selected.";

        return;
    }

    try {

        const url =
`${SUPABASE_CONFIG.url}/rest/v1/songs?id=eq.${songId}&select=*`;

        const response = await fetch(url, {
            headers: {
                apikey: SUPABASE_CONFIG.key,
                Authorization:
                    `Bearer ${SUPABASE_CONFIG.key}`
            }
        });

        if (!response.ok) {
            throw new Error(`HTTP ${response.status}`);
        }

        const songs =
            await response.json();

        const song =
            songs[0];

        detailsStatus.remove();

        songDetails.innerHTML = `
    <div class="details-card">

        <img
            src="${song.image_url}"
            alt="${song.title}"
            class="details-cover">

        <div class="details-info">

            <h2>${song.title}</h2>

            <p><strong>Artist:</strong> ${song.artist}</p>

            <p><strong>Album:</strong> ${song.album}</p>

            <p><strong>Category:</strong> ${song.category}</p>

            <p><strong>Release Year:</strong> ${song.release_year}</p>

            <p><strong>Description:</strong></p>

            <p>${song.description}</p>

            <a
                href="${song.spotify_url}"
                target="_blank">

                Open in Spotify

            </a>

        </div>

    </div>
`;

    }
    catch (error) {

        console.error(error);

        detailsStatus.textContent =
            `Could not load song: ${error.message}`;
    }
}

loadSong();