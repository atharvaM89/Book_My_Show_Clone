const params = new URLSearchParams(window.location.search);
const bookingId = params.get("bookingId");

async function loadBooking() {
    try {
        const booking = await apiGet(`/bookings/${bookingId}`);
        const div = document.getElementById("bookingDetails");

        div.innerHTML = `
            <h3>Booking Number</h3>
            <p>${booking.bookingNumber}</p>

            <h4>Movie</h4>
            <p>${booking.show.movie.title}</p>

            <h4>Theater</h4>
            <p>${booking.show.screen.theater.name}</p>

            <h4>Seats</h4>
            <p>${booking.seats.map(s => s.seat.seatNumber).join(", ")}</p>

            <h4>Total Amount</h4>
            <p>₹ ${booking.totalAmount}</p>

            <h4>Status</h4>
            <p>${booking.status}</p>
        `;
    } catch (err) {
        alert("Failed to load booking");
        console.error(err);
    }
}


const user = JSON.parse(localStorage.getItem("user"));

if (!user) {
    alert("Please login first");
    window.location.href = "login.html";
}

const params = new URLSearchParams(window.location.search);
const bookingId = params.get("bookingId");

async function loadBooking() {
    try {
        const booking = await apiGet(`/bookings/${bookingId}`);
        const div = document.getElementById("bookingDetails");

        div.innerHTML = `
            <h3>Booking Number</h3>
            <p>${booking.bookingNumber}</p>

            <h4>Movie</h4>
            <p>${booking.show.movie.title}</p>

            <h4>Theater</h4>
            <p>${booking.show.screen.theater.name}</p>

            <h4>Seats</h4>
            <p>${booking.seats.map(s => s.seat.seatNumber).join(", ")}</p>

            <h4>Total Amount</h4>
            <p>₹ ${booking.totalAmount}</p>

            <h4>Status</h4>
            <p>${booking.status}</p>
        `;
    } catch (err) {
        alert("Failed to load booking");
        console.error(err);
    }
}

loadBooking();