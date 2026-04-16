async function loadMovies() {
    try {
        const movies = await apiGet("/movies");
        const container = document.getElementById("moviesContainer");

        movies.forEach(movie => {
            const card = document.createElement("div");
            card.className = "card";

            card.innerHTML = `
                <h3>${movie.title}</h3>
                <p>${movie.genre} | ${movie.language}</p>
                <p>Duration: ${movie.durationMins} mins</p>
                <button onclick="openMovie(${movie.id})">View Shows</button>
            `;

            container.appendChild(card);
        });
    } catch (err) {
        alert("Failed to load movies");
        console.error(err);
    }
}

function openMovie(movieId) {
    window.location.href = `movie.html?movieId=${movieId}`;
}

loadMovies();