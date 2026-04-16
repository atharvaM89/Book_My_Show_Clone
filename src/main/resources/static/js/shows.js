const params = new URLSearchParams(window.location.search);
const movieId = params.get("movieId");

async function loadShows() {
    try {
        const shows = await apiGet(`/shows/movie/${movieId}`);
        const container = document.getElementById("showsContainer");

        if (shows.length === 0) {
            container.innerHTML = "<p>No shows available.</p>";
            return;
        }

        shows.forEach(show => {
            const card = document.createElement("div");
            card.className = "card";

            card.innerHTML = `
                <h3>${show.movie.title}</h3>
                <p><b>Theater:</b> ${show.screen.theater.name}</p>
                <p><b>City:</b> ${show.screen.theater.city}</p>
                <p><b>Screen:</b> ${show.screen.name}</p>
                <p><b>Time:</b> ${formatTime(show.startTime)}</p>
                <button onclick="selectSeats(${show.id})">Select Seats</button>
            `;

            container.appendChild(card);
        });
    } catch (err) {
        alert("Failed to load shows");
        console.error(err);
    }
}

function selectSeats(showId) {
    window.location.href = `seats.html?showId=${showId}`;
}

function formatTime(dateTime) {
    const date = new Date(dateTime);
    return date.toLocaleString();
}

loadShows();