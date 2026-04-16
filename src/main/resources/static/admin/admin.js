const user = JSON.parse(localStorage.getItem("user"));

if (!user || user.role !== "ADMIN") {
    alert("Admin access only");
    window.location.href = "/login.html";
}

const baseUrl = "http://localhost:8080";

function addMovie() {
    fetch(baseUrl + "/api/movies", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
            title: movieTitle.value,
            language: movieLanguage.value,
            genre: movieGenre.value
        })
    })
        .then(res => res.json())
        .then(data => result.innerText = "Movie Created ID: " + data.id);
}

function addTheater() {
    fetch(baseUrl + "/api/admin/theaters", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
            name: theaterName.value,
            city: theaterCity.value,
            address: "NA",
            totalScreens: 5
        })
    })
        .then(res => res.json())
        .then(data => result.innerText = "Theater ID: " + data.id);
}

function addScreen() {
    fetch(`${baseUrl}/api/admin/screens?theaterId=${screenTheaterId.value}&name=${screenName.value}&totalSeats=${totalSeats.value}`, {
        method: "POST"
    })
        .then(res => res.json())
        .then(data => result.innerText = "Screen ID: " + data.id);
}

function generateSeats() {
    fetch(`${baseUrl}/api/admin/seats/generate?screenId=${seatScreenId.value}&rows=${rows.value}&cols=${cols.value}`, {
        method: "POST"
    })
        .then(res => res.text())
        .then(msg => result.innerText = msg);
}

function deleteShow() {

    const showId = document.getElementById("deleteShowId").value;

    if (!showId) {
        alert("Enter Show ID");
        return;
    }

    if (!confirm("Are you sure you want to delete this show?")) return;

    fetch(`/api/shows/${showId}`, {
        method: "DELETE"
    })
        .then(res => {
            if (!res.ok) throw new Error("Failed to delete show");
            return res.text();
        })
        .then(msg => {
            alert(msg);
        })
        .catch(err => {
            console.error(err);
            alert("Delete failed");
        });
}
async function loadShows() {
    const shows = await fetch("/api/shows").then(res => res.json());
    const div = document.getElementById("showList");

    div.innerHTML = "";

    shows.forEach(show => {
        const p = document.createElement("p");
        p.innerHTML = `
            Show ID: ${show.id} |
            Movie: ${show.movie.title} |
            <button onclick="deleteShowById(${show.id})">Delete</button>
        `;
        div.appendChild(p);
    });
}

function deleteMovie() {

    const movieId = document.getElementById("deleteMovieId").value;

    if (!movieId) {
        alert("Enter Movie ID");
        return;
    }

    if (!confirm("This will delete movie and all its shows. Continue?")) return;

    fetch(`/api/movies/${movieId}`, {
        method: "DELETE"
    })
        .then(res => {
            if (!res.ok) throw new Error("Delete failed");
            return res.text();
        })
        .then(msg => {
            alert(msg);
        })
        .catch(err => {
            console.error(err);
            alert("Failed to delete movie");
        });
}
async function loadMovies() {
    const movies = await fetch("/api/movies").then(res => res.json());
    const div = document.getElementById("movieList");

    div.innerHTML = "";

    movies.forEach(movie => {
        const p = document.createElement("p");
        p.innerHTML = `
            Movie ID: ${movie.id} |
            ${movie.title}
            <button onclick="deleteMovieById(${movie.id})">Delete</button>
        `;
        div.appendChild(p);
    });
}

function deleteMovieById(id) {
    if (!confirm("Delete movie and all its shows?")) return;

    fetch(`/api/movies/${id}`, { method: "DELETE" })
        .then(() => {
            alert("Movie deleted");
            loadMovies();
        });
}

loadMovies();
function deleteShowById(id) {
    if (!confirm("Delete show?")) return;

    fetch(`/api/shows/${id}`, { method: "DELETE" })
        .then(() => {
            alert("Show deleted");
            loadShows();
        });
}

loadShows();
function createShow() {
    fetch(baseUrl + "/api/shows", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
            movie: { id: showMovieId.value },
            screen: { id: showScreenId.value },
            startTime: startTime.value,
            endTime: endTime.value
        })
    })
        .then(res => res.json())
        .then(data => result.innerText = "Show Created ID: " + data.id);
}